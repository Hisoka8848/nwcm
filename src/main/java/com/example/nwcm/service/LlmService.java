package com.example.nwcm.service;

import com.example.nwcm.model.vo.ExhibitionRowVO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LlmService {

    private final WebClient webClient;

    private final String workflowApiKey;

    private  final String workflowUrl;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public LlmService(WebClient.Builder webClientBuilder, @Value("${dify.workflow.recommendation.api-key}") String workflowApiKey, @Value("${dify.workflow.recommendation.url}") String workflowUrl) {
        this.webClient = webClientBuilder.build();
        this.workflowApiKey = workflowApiKey;
        this.workflowUrl = workflowUrl;
    }

    public String uploadFileToDify(MultipartFile file) {
        MultipartBodyBuilder builder = new MultipartBodyBuilder();

        builder.part("file", file.getResource())
                .filename(file.getOriginalFilename())
                .contentType(MediaType.APPLICATION_OCTET_STREAM);

        builder.part("user", "simulated-defense-user");

        JsonNode response = webClient.post()
                .uri("http://localhost/v1/files/upload") // Dify 的文件上传接口
                .header("Authorization", "Bearer " + workflowApiKey)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(builder.build()))
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        return response.get("id").asText(); // 返回 file_id
    }

    // 2. 新增：执行工作流
    public List<ExhibitionRowVO> runWorkflow(String fileId) {
        // 构造 Dify 工作流输入格式
        // 假设工作流中变量名为 "file"，类型为 Document
        Map<String, Object> inputs = new HashMap<>();
        inputs.put("inputfile", Map.of(
                "transfer_method", "local_file",
                "upload_file_id", fileId,
                "type", "document"
        ));

        Map<String, Object> body = new HashMap<>();
        body.put("inputs", inputs);
        body.put("response_mode", "blocking"); // 使用阻塞模式直到运行结束
        body.put("user", "simulated-defense-user");

        JsonNode response = webClient.post()
                .uri(workflowUrl)
                .header("Authorization", "Bearer " + workflowApiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        resp -> resp.bodyToMono(String.class)
                                .flatMap(bodyy -> Mono.error(new RuntimeException(
                                        "HTTP " + resp.statusCode() + ": " + bodyy))))
                .bodyToMono(JsonNode.class)
                .block();

        try {
            // 1. 提取原始字符串并清洗 Markdown 标签
            String rawOutline = response.path("data").path("outputs").path("outline").asText();
            String cleanJson = rawOutline.replace("```json", "").replace("```", "").trim();

            // 2. 解析 JSON
            JsonNode rootNode = objectMapper.readTree(cleanJson);
            JsonNode l1Array = rootNode.path("展示大纲");

            List<ExhibitionRowVO> flatList = new ArrayList<>();

            // 3. 严格按照你提供的数据结构进行嵌套循环
            if (l1Array.isArray()) {
                for (JsonNode l1Node : l1Array) {
                    String l1Title = l1Node.path("一级内容标题").asText();

                    JsonNode l2Array = l1Node.path("二级内容");
                    for (JsonNode l2Node : l2Array) {
                        String l2Title = l2Node.path("二级内容标题").asText();

                        JsonNode l3Array = l2Node.path("三级内容");
                        for (JsonNode l3Node : l3Array) {
                            String l3Title = l3Node.path("三级内容标题").asText();

                            JsonNode resultList = l3Node.path("成果列表");
                            for (JsonNode resNode : resultList) {
                                // 创建打平后的行对象
                                ExhibitionRowVO row = new ExhibitionRowVO();

                                // 映射层级标题
                                row.setLevel1(l1Title);
                                row.setLevel2(l2Title);
                                row.setLevel3(l3Title);

                                // 映射成果核心字段 (严格对应你给出的 JSON 键名)
                                row.setTitle(resNode.path("成果标题").asText());
                                row.setIntro(resNode.path("成果简介").asText());

                                // 将 JSON 中的 "展示形式" 映射到 VO 的 suggestion 字段
                                row.setSuggestion(resNode.path("展示形式").asText());

                                row.setUnit(resNode.path("提供单位").asText());

                                // 将 JSON 中的 "联系人和联系方式" 映射到 VO 的 contact 字段
                                row.setContact(resNode.path("联系人和联系方式").asText());

                                // 模版中有的字段但 JSON 中没有的，设为空字符串
                                row.setMaterial("");

                                flatList.add(row);
                            }
                        }
                    }
                }
            }

            return flatList;

        } catch (Exception e) {
            throw new RuntimeException("解析 AI 大纲数据失败: " + e.getMessage());
        }
    }

}
