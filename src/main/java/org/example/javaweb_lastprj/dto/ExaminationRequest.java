package org.example.javaweb_lastprj.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ExaminationRequest {

    private String symptoms;

    private String diagnosis;

    private String treatmentPlan;

    private List<Long> medicineIds = new ArrayList<>();

    private List<Integer> quantities = new ArrayList<>();

    private List<String> dosages = new ArrayList<>();

    private List<String> instructions = new ArrayList<>();
}
