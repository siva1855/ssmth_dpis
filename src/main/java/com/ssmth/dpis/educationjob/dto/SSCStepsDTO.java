package com.ssmth.dpis.educationjob.dto;

public class SSCStepsDTO {

	private String key;
	private String url;
	private String label;

	public SSCStepsDTO(String key, String url, String label) {
		super();
		this.key = key;
		this.url = url;
		this.label = label;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

}
