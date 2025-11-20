package com.smartjava.quartz.mail;

import java.util.List;
import java.util.Map;

/**
 * DTO for advanced request
 */
public class AdvancedMailRequest {
	private String from;
	private String to;
	private String[] cc;
	private String[] bcc;
	private String replyTo;
	private String subject;
	private String body;
	private boolean html;
	private List<String> attachmentPaths; // file system paths
	private Map<String, String> inlineImages; // cid -> path
	private Map<String, String> headers;

	public String getFrom() {
		return from;
	}

	public void setFrom(String from) {
		this.from = from;
	}

	public String getTo() {
		return to;
	}

	public void setTo(String to) {
		this.to = to;
	}

	public String[] getCc() {
		return cc;
	}

	public void setCc(String[] cc) {
		this.cc = cc;
	}

	public String[] getBcc() {
		return bcc;
	}

	public void setBcc(String[] bcc) {
		this.bcc = bcc;
	}

	public String getReplyTo() {
		return replyTo;
	}

	public void setReplyTo(String replyTo) {
		this.replyTo = replyTo;
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getBody() {
		return body;
	}

	public void setBody(String body) {
		this.body = body;
	}

	public boolean isHtml() {
		return html;
	}

	public void setHtml(boolean html) {
		this.html = html;
	}

	public List<String> getAttachmentPaths() {
		return attachmentPaths;
	}

	public void setAttachmentPaths(List<String> attachmentPaths) {
		this.attachmentPaths = attachmentPaths;
	}

	public Map<String, String> getInlineImages() {
		return inlineImages;
	}

	public void setInlineImages(Map<String, String> inlineImages) {
		this.inlineImages = inlineImages;
	}

	public Map<String, String> getHeaders() {
		return headers;
	}

	public void setHeaders(Map<String, String> headers) {
		this.headers = headers;
	}

}