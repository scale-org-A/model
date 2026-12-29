package com.ikas.ai.server.module.data.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.Document;

import java.util.List;


/**
 * @author hu.bowei
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataSetResult {

	private List<Document> result;
	private List<String> columns;
	private Long total;

}
