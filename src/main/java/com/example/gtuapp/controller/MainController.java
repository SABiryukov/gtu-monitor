package com.example.gtuapp.controller;

import com.example.gtuapp.entity.EquipmentData;
import com.example.gtuapp.repository.EquipmentDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class MainController {

    private final EquipmentDataRepository dataRepository;

    @GetMapping("/")
    public String index(Model model) {
        List<EquipmentData> data = dataRepository.findAllByOrderByTimestampDesc();
        model.addAttribute("data", data);
        model.addAttribute("totalRecords", data.size());
        return "index";
    }
}