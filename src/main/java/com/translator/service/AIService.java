package com.translator.service;

public interface AIService {
    String translateToDarija(String englishText) throws Exception;
    String getServiceName();
}
