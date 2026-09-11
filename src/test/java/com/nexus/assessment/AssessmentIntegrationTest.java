package com.nexus.assessment;

import com.nexus.assessment.dto.StartAssessmentRequest;
import com.nexus.assessment.dto.StartAssessmentResponse;
import com.nexus.assessment.dto.QuestionDto;
import com.nexus.assessment.dto.SubmitAssessmentRequest;
import com.nexus.assessment.dto.SubmitAssessmentResponse;
import com.nexus.common.response.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.boot.test.web.client.TestRestTemplate;

import java.util.*;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AssessmentIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void fullAssessmentFlow() {
        String base = "http://localhost:" + port;

        // 1) Register user
        Map<String, String> reg = Map.of("name", "Test User", "email", "testuser@example.com", "password", "Secret123!");
        ResponseEntity<Map> regResp = restTemplate.postForEntity(base + "/api/v1/auth/register", reg, Map.class);
        assertEquals(HttpStatus.OK, regResp.getStatusCode());
        Map regBody = regResp.getBody();
        assertTrue((Boolean) regBody.get("success"));
        Map data = (Map) regBody.get("data");
        String token = (String) data.get("token");
        assertNotNull(token);

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 2) Get a technology id
        ResponseEntity<Map> techResp = restTemplate.exchange(base + "/api/v1/technologies", HttpMethod.GET, new HttpEntity<>(headers), Map.class);
        assertEquals(HttpStatus.OK, techResp.getStatusCode());
        Map techBody = techResp.getBody();
        List techList = (List) techBody.get("data");
        assertFalse(techList.isEmpty());
        Map firstTech = (Map) techList.get(0);
        Integer techId = (Integer) firstTech.get("id");

        // 3) Start assessment
        StartAssessmentRequest startReq = new StartAssessmentRequest();
        startReq.setTechnologyId(Long.valueOf(techId));
        startReq.setTotalQuestions(3);
        startReq.setDurationMinutes(10);

        ResponseEntity<Map> startResp = restTemplate.exchange(base + "/api/v1/assessments/start", HttpMethod.POST, new HttpEntity<>(startReq, headers), Map.class);
        assertEquals(HttpStatus.OK, startResp.getStatusCode());
        Map startBody = startResp.getBody();
        Map startData = (Map) startBody.get("data");
        Integer assessmentId = (Integer) startData.get("assessmentId");
        assertNotNull(assessmentId);

        // 4) Get questions
        ResponseEntity<Map> qsResp = restTemplate.exchange(base + "/api/v1/assessments/" + assessmentId + "/questions", HttpMethod.GET, new HttpEntity<>(headers), Map.class);
        assertEquals(HttpStatus.OK, qsResp.getStatusCode());
        Map qsBody = qsResp.getBody();
        List questions = (List) qsBody.get("data");
        assertEquals(3, questions.size());

        // 5) Submit answers - choose first option (A) for all
        List<Map<String,Object>> answers = new ArrayList<>();
        for (Object o : questions) {
            Map q = (Map) o;
            Integer qid = (Integer) q.get("id");
            Map<String,Object> a = new HashMap<>();
            a.put("questionId", qid);
            a.put("answer", "A");
            answers.add(a);
        }
        Map submitReq = Map.of("answers", answers);
        ResponseEntity<Map> submitResp = restTemplate.exchange(base + "/api/v1/assessments/" + assessmentId + "/submit", HttpMethod.POST, new HttpEntity<>(submitReq, headers), Map.class);
        assertEquals(HttpStatus.OK, submitResp.getStatusCode());
        Map submitBody = submitResp.getBody();
        Map submitData = (Map) submitBody.get("data");
        Double overall = (Double) submitData.get("overallScore");
        assertNotNull(overall);

        Map<String, Double> skillScores = (Map<String, Double>) submitData.get("skillScores");
        assertFalse(skillScores.isEmpty());
    }
}
