package com.lingoala.content.service;

import com.lingoala.content.dto.SubjectDto;

import java.util.List;

public interface SubjectService extends CrudService<SubjectDto> {

    List<SubjectDto> readAll(String name);
}
