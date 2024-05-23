package com.nt.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class MintTransDTO {

    private String from;

    private String to;

    private String rootHash;

    private String transHash;

}
