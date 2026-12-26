package com.ssmth.dpis.common.util;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.persistence.Tuple;
import jakarta.persistence.TupleElement;

public class CommonUtils {

	private static final Logger logger = LoggerFactory.getLogger(CommonUtils.class);

	private static final int CURRENT_YEAR;

	static {
		CURRENT_YEAR = LocalDate.now().getYear();
		logger.info("Current Year: {}", CURRENT_YEAR);
	}

	public static int getCurrentYear() {
		return CURRENT_YEAR;
	}

	public static List<Map<String, Object>> convertTuplesToListMap(List<Tuple> tuples) {
		List<Map<String, Object>> result = new ArrayList<>();
		for (Tuple single : tuples) {
			Map<String, Object> tempMap = new HashMap<>();
			for (TupleElement<?> key : single.getElements()) {
				tempMap.put(key.getAlias(), single.get(key));
			}
			result.add(tempMap);
		}
		return result;
	}
	
	
}
