package com.example.conversion_service.convertation;

import java.io.InputStream;

public interface AllConversion {
    boolean supportType(String extension);
    byte[] convert(InputStream inputStream);
}
