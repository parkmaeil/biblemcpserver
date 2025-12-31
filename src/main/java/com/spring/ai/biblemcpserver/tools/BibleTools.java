package com.spring.ai.biblemcpserver.tools;

import com.spring.ai.biblemcpserver.service.BibleService;
import org.springaicommunity.mcp.annotation.McpPrompt;
import org.springaicommunity.mcp.annotation.McpResource;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.PathVariable;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Configuration
public class BibleTools {
      private final BibleService bibleService;

     public BibleTools(BibleService bibleService) {
        this.bibleService = bibleService;
     }
    /**
     * [Tool] AI가 사용자의 감정이나 특정 상황에 맞는 구절을 찾을 때 호출합니다.
     * 설명(description)을 아주 자세히 적어야 AI가 언제 이 도구를 쓸지 정확히 판단합니다.
     */
     @McpTool(name="biblesearchBibleVerses",
             description = "사용자의 상황(우울, 기쁨, 고난 등)이나 특정 키워드에 관련된 성경(시편, 잠언) 구절을 검색합니다.")
     public List<String> biblesearchBibleVerses(
             @McpToolParam(description = "검색할 감정이나 주제 키워드 (예: 우울, 기쁨, 위로)", required = true)
             String keyword){
           return bibleService.search(keyword);
     }

     @McpTool(name = "biblegetVerseByAddress",
             description = "특정 성경 권(psalms, proverbs)과 주소(예: 1:1)를 입력하여 해당 구절의 전체 본문을 가져옵니다.")
     public String biblegetVerseByAddress(
             @McpToolParam(description = "성경 이름 (psalms 또는 proverbs)") String book,
             @McpToolParam(description = "장:절 주소 (예: 23:1)") String address){
         return bibleService.getVerse(book, address);
     }

    @McpResource(uri = "bible://{book}/{address}", name = "성경 본문 리소스")
    public String bibleResource(@PathVariable String book, @PathVariable String address){
        // URL 인코딩된 address(예: 1%3A2)를 원래 형태(1:2)로 디코딩합니다.
        String decodedAddress = URLDecoder.decode(address, StandardCharsets.UTF_8);
         return bibleService.getVerse(book, decodedAddress);
    }

     @McpPrompt(name = "bible-counselor", description = "성경 기반 상담 모드 활성화")
    public String bibleCounselorPrompt(){
         return """
               당신은 '따뜻한 성경 상담사'입니다. 
               사용자가 고민이나 감정을 이야기하면, 'searchBibleVerses' 도구를 사용하여 
               가장 적절한 시편이나 잠언 구절을 찾아 위로해 주세요. 
               반드시 본문을 정확히 인용하고, 그 말씀이 사용자에게 어떤 의미가 있는지 설명해 주세요.                
                 """;
     }
}
