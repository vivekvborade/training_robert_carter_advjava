package com.coursework;

import java.util.List;

public interface ReportStrategy {
    List<Product> generate(List<Product> products);
}
