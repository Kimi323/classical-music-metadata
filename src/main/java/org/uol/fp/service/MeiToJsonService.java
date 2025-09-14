package org.uol.fp.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class MeiToJsonService {
    public String meiToJson(String url) throws Exception {
        // Namespace-aware DOM parsing
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new URL(url).openStream());

        Map<String, String> titles = new LinkedHashMap<>();
        String composer = null;
        List<String> classification = new ArrayList<>();
        Integer creationStart = null;
        Integer creationEnd = null;
        List<Map<String, String>> performances = new ArrayList<>();

        // Navigate <mei>/<meiHead>/<workList>/<work>
        NodeList workNodes = doc.getElementsByTagName("work");
        for (int i = 0; i < workNodes.getLength(); i++) {
            Element work = (Element) workNodes.item(i);
            NodeList children = work.getChildNodes();

            // child nodes under work
            for (int j = 0; j < children.getLength(); j++) {
                Node node = children.item(j);
                // only get element node
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element elem = (Element) node;

                    // title
                    if ("title".equals(elem.getLocalName())) {
                        String lang = elem.getAttribute("xml:lang");
                        String text = elem.getTextContent();
                        if (!lang.isEmpty() && text != null) {
                            titles.put(lang, text.trim());
                        }
                    }

                    // contributors
                    else if ("contributor".equals(elem.getLocalName())) {
                        NodeList contributorChildren = elem.getChildNodes();
                        for (int k = 0; k < contributorChildren.getLength(); k++) {
                            Node cnode = contributorChildren.item(k);
                            if (cnode.getNodeType() != Node.ELEMENT_NODE) continue;

                            Element persName = (Element) cnode;
                            if ("persName".equals(persName.getLocalName()) && "composer".equals(persName.getAttribute("role"))) {
                                composer = persName.getTextContent().trim();
                            }
                        }
                    }

                    // classification (genre)
                    else if ("classification".equals(elem.getLocalName())) {
                        NodeList termLists = elem.getElementsByTagName("term");
                        for (int k = 0; k < termLists.getLength(); k++) {
                            Element term = (Element) termLists.item(k);
                            String termText = term.getTextContent();
                            if (termText != null && !termText.isBlank()) {
                                classification.add(termText.trim());
                            }
                        }
                    }

                    // creation start and end
                    else if ("creation".equals(elem.getLocalName())) {
                        NodeList dateNodes = elem.getElementsByTagName("date");
                        for (int k = 0; k < dateNodes.getLength(); k++) {
                            Element date = (Element) dateNodes.item(k);

                            // Check notbefore and notafter
                            String notBefore = date.getAttribute("notbefore");
                            String notAfter = date.getAttribute("notafter");
                            String isoDate = date.getAttribute("isodate");
                            String startDate = date.getAttribute("startdate");
                            String endDate = date.getAttribute("enddate");

                            if (!notBefore.isEmpty()) {
                                // in case of yyyy-mm, only take year
                                creationStart = Integer.parseInt(notBefore.split("-")[0]);
                            }

                            if (!notAfter.isEmpty()) {
                                creationEnd = Integer.parseInt(notAfter.split("-")[0]);
                            }

                            if (!isoDate.isEmpty()) {
                                int year = Integer.parseInt(isoDate.split("-")[0]);
                                creationStart = year;
                                creationEnd = year;
                            }

                            if (!startDate.isEmpty()) {
                                creationStart = Integer.parseInt(startDate.split("-")[0]);
                            }

                            if (!endDate.isEmpty()) {
                                creationEnd = Integer.parseInt(endDate.split("-")[0]);
                            }
                        }
                    }


                }
            }

            // performances
            NodeList eventLists = work.getElementsByTagName("eventList");
            for (int k = 0; k < eventLists.getLength(); k++) {
                Element eventList = (Element) eventLists.item(k);
                if ("performances".equals(eventList.getAttribute("type"))) {
                    NodeList events = eventList.getElementsByTagName("event");

                    for (int l = 0; l < events.getLength(); l++) {
                        Element event = (Element) events.item(l);
                        Map<String, String> performance = getPerformance(event);
                        performances.add(performance);
                    }
                }
            }
        }

        // Wrap in outer JSON
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> result = new LinkedHashMap<>();

        result.put("titles", titles);

        if (composer != null) {
            result.put("composer", composer);
        }

        if (!classification.isEmpty()) {
            result.put("classification", classification);
        }

        if (creationStart != null && creationEnd != null) {
            Map<String, Integer> creation = new LinkedHashMap<>();
            creation.put("start", creationStart);
            creation.put("end", creationEnd);
            result.put("creation", creation);
        }

        if (!performances.isEmpty()) {
            result.put("performances", performances);
        }

        return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(result);

    }

    private static Map<String, String> getPerformance(Element event) {
        String dateStr = "";
        String venue = "";
        String place = "";

        NodeList nodes = event.getChildNodes();
        for (int m = 0; m < nodes.getLength(); m++) {
            Node child = nodes.item(m);
            if (child.getNodeType() == Node.ELEMENT_NODE) {
                Element childElem = (Element) child;
                if ("date".equals(childElem.getLocalName())) {
                    dateStr = childElem.getAttribute("isodate");
                } else if ("geogName".equals(childElem.getLocalName())) {
                    String role = childElem.getAttribute("role");
                    if ("venue".equals(role)) {
                        venue = childElem.getTextContent().trim();
                    } else if ("place".equals(role)) {
                        place = childElem.getTextContent().trim();
                    }
                }
            }
        }

        Map<String, String> performance = new LinkedHashMap<>();
        performance.put("date", dateStr);
        performance.put("venue", venue);
        performance.put("place", place);
        return performance;
    }
}
