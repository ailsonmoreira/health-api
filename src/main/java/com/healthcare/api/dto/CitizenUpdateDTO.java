package com.healthcare.api.dto;

import com.healthcare.api.enums.EducationLevel;
import com.healthcare.api.enums.Gender;
import com.healthcare.api.enums.Race;

public record CitizenUpdateDTO(

    String name,

    String phone,

    Gender gender,

    EducationLevel educationLevel,

    Race race,

    Boolean diabetes,

    Boolean smoker,

    Boolean alcoholUse,

    Boolean heartDisease,

    Boolean pregnant,

    Boolean respiratoryDisease
){}
