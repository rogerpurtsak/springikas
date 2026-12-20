package com.example.springikas;

import java.util.Random;

import org.springframework.stereotype.Service;

@Service
public class ExcuseService {
    
    public String generateExcuse() {
         String[] excuse = {
            "bambam", "rahrah", "biribiri"
        };

        int index = new Random().nextInt(excuse.length);
        return excuse[index];
    }
}
