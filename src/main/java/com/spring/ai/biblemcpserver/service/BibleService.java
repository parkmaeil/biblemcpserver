package com.spring.ai.biblemcpserver.service;

import jakarta.annotation.PostConstruct;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BibleService {
    private final ResourceLoader resourceLoader;
    // 주소 예: "psalms-1:1" -> "복 있는 사람은..."
    private final Map<String, String> bibleMap=new HashMap<>();
    public BibleService(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }
    @PostConstruct
    public void init() throws IOException{
        loadBibleFile("psalms");
        loadBibleFile("proverbs");
    }
    private void loadBibleFile(String book)  throws IOException{
               Resource resource=resourceLoader.getResource("classpath:bible/"+book+".txt");
               try(BufferedReader br=new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))){
                     String line;
                    // 시1:2 오직 여호와의 율법을 즐거워하여 그의 율법을 주야로 묵상하는도다
                     while((line=br.readLine())!=null){
                         int splitIdx=line.indexOf(" ");
                         if(splitIdx !=-1){
                             String address=line.substring(0, splitIdx).replaceAll("[시잠]",""); // "1:1"
                             String content=line.substring(splitIdx+1); // "복 있는 사람은..."
                             bibleMap.put(book+"-"+address, content);  // psalms-1:1 , 복 있는 사람은
                         }
                     }
               }
    }
    // 키워드 검색(우울, 기쁨....)
    public List<String> search(String keyword){
         return bibleMap.entrySet().stream()
                 .filter(e->e.getValue().contains(keyword))
                 .map(e->e.getKey()+": "+e.getValue())
                 .limit(10)
                 .toList(); // psalms-1:1: 복 있는 사람은
    }

     // 특정 주소를 기반으로 단일 구절을 가져오는 핵심 메소드
    public String getVerse(String book, String address){
        String key=book.toLowerCase()+"-"+address; // psalms-1:1
        return bibleMap.getOrDefault(key, "요청하신 "+book+" "+address+" 구절을 찾을 수 없습니다.");
    }
}
