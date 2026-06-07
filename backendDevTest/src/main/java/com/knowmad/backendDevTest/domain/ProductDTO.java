package com.knowmad.backendDevTest.domain;

import java.math.BigDecimal;

public record ProductDTO(String id,
                         String name,
                         BigDecimal price,
                         boolean availability)
{}
