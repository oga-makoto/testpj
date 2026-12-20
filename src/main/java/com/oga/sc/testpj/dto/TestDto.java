package com.oga.sc.testpj.dto;

import com.opencsv.bean.CsvBindByName;

public record TestDto(
        @CsvBindByName(column = "name") String name,
        @CsvBindByName(column = "age") int age) {
}
