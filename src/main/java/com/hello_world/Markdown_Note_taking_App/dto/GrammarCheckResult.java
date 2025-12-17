package com.hello_world.Markdown_Note_taking_App.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class GrammarCheckResult {
    private List<String> issues;

}
