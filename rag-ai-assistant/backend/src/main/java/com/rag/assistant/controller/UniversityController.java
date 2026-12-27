package com.rag.assistant.controller;

import com.fasterxml.jackson.databind.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.*;
import java.io.*;
import java.util.*;

@RestController @RequestMapping("/api/universities")
public class UniversityController {
    @GetMapping public List<Map<String,Object>> list() throws Exception {
        ClassPathResource resource=new ClassPathResource("university-rankings.csv");
        if(!resource.exists()) return List.of();
        List<Map<String,Object>> rows=new ArrayList<>();
        try(var r=new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
            String header=r.readLine(); if(header==null)return rows;
            String[] keys=header.split(",");
            String line;
            while((line=r.readLine())!=null){
                String[] values=line.split(",",-1);
                Map<String,Object> row=new LinkedHashMap<>();
                for(int i=0;i<keys.length&&i<values.length;i++){
                    String v=values[i].trim();
                    if(v.isBlank()) row.put(keys[i],"");
                    else if(keys[i].contains("score")||keys[i].equals("ranking")) {
                        try{row.put(keys[i],Double.parseDouble(v));}catch(Exception e){row.put(keys[i],v);}
                    } else row.put(keys[i],v);
                }
                rows.add(row);
            }
        }
        return rows;
    }
}
