package org.uol.fp.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.uol.fp.service.MeiToJsonService;

@RestController
@RequestMapping("/mei")
public class MeiController {
    private final MeiToJsonService meiToJsonService;

    public MeiController(MeiToJsonService service) {
        this.meiToJsonService = service;
    }

    @GetMapping("/xml")
    public String getJson(@RequestParam String url) throws Exception {
        return meiToJsonService.meiToJson(url);
    }
}
