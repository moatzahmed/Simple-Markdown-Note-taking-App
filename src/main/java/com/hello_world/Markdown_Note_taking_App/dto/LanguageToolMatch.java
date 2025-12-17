package com.hello_world.Markdown_Note_taking_App.dto;


import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class LanguageToolMatch {
    private String message;
    private String shortMessage;
    private int offset;
    private int length;
    private List<LanguageToolReplacement> replacements;
}
