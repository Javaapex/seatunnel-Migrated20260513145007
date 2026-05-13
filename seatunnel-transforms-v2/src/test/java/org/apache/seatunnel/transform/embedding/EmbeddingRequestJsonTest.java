/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.seatunnel.transform.embedding;

import org.apache.seatunnel.shade.com.fasterxml.jackson.core.type.TypeReference;
import org.apache.seatunnel.shade.com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.seatunnel.shade.com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.seatunnel.shade.com.google.common.collect.Lists;

import org.apache.seatunnel.transform.nlpmodel.embedding.remote.amazon.BedrockModel;
import org.apache.seatunnel.transform.nlpmodel.embedding.remote.custom.CustomModel;
import org.apache.seatunnel.transform.nlpmodel.embedding.remote.doubao.DoubaoModel;
import org.apache.seatunnel.transform.nlpmodel.embedding.remote.openai.OpenAIModel;
import org.apache.seatunnel.transform.nlpmodel.embedding.remote.qianfan.QianfanModel;
import org.apache.seatunnel.transform.nlpmodel.embedding.remote.zhipu.ZhipuModel;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EmbeddingRequestJsonTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Test
    void testOpenAIRequestJson() throws IOException {
        OpenAIModel model =
                new OpenAIModel(
                        "apikey", "modelName", "https://api.openai.com/v1/chat/completions", 1);
        ObjectNode node =
                model.createJsonNodeFromData(
                        new Object[] {
                            "Determine whether someone is Chinese or American by their name"
                        });
        Assertions.assertEquals(
                "{\"model\":\"modelName\",\"input\":\"Determine whether someone is Chinese or American by their name\"}",
                OBJECT_MAPPER.writeValueAsString(node));
        model.close();
    }

    @Test
    void testDoubaoRequestJson() throws IOException {
        DoubaoModel model =
                new DoubaoModel(
                        "apikey", "modelName", "https://api.doubao.io/v1/chat/completions", 1);
        ObjectNode node =
                model.createJsonNodeFromData(
                        new Object[] {
                            "Determine whether someone is Chinese or American by their name"
                        });
        Assertions.assertEquals(
                "{\"model\":\"modelName\",\"input\":[\"Determine whether someone is Chinese or American by their name\"]}",
                OBJECT_MAPPER.writeValueAsString(node));
        model.close();
    }

    @Test
    void testQianfanRequestJson() throws IOException {
        QianfanModel model =
                new QianfanModel(
                        "apikey",
                        "secretKey",
                        "modelName",
                        "https://api.qianfan.io/v1/chat/completions",
                        1,
                        "xxxx",
                        "xxxxxxx");
        ObjectNode node =
                model.createJsonNodeFromData(
                        new Object[] {
                            "Determine whether someone is Chinese or American by their name"
                        });
        Assertions.assertEquals(
                "{\"input\":[\"Determine whether someone is Chinese or American by their name\"]}",
                OBJECT_MAPPER.writeValueAsString(node));
        model.close();
    }

    @Test
    void testZhipuRequestJson() throws IOException {
        ZhipuModel model =
                new ZhipuModel(
                        "apikey",
                        "modelName",
                        "https://open.bigmodel.cn/api/paas/v4/embeddings",
                        64
                        1);
        ObjectNode node =
                model.createJsonNodeFromData(
                        new Object[] {
                            "Determine whether someone is Chinese or American by their name"
                        });
        Assertions.assertEquals(
                "{\"model\":\"modelName\",\"dimensions\":64,\"input\":[\"Determine whether someone is Chinese or American by their name\"]}",
                OBJECT_MAPPER.writeValueAsString(node));
        model.close();
    }

    @Test
    void testCustomRequestJson() throws IOException {
        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("Authorization", "Bearer " + "apikey");
        Map<String, Object> body = new HashMap<>();
        body.put("model1", "${model}");
        body.put("input1", Lists.newArrayList("${input}", "${input}"));

        CustomModel model =
                new CustomModel(
                        "modelName",
                        "https://api.custom.com/v1/chat/completions",
                        header,
                        body,
                        "$.data[*].embedding",
                        1);
        ObjectNode node =
                model.createJsonNodeFromData(
                        new Object[] {
                            "Determine whether someone is Chinese or American by their name"
                        });
        Assertions.assertEquals(
                "{\"model1\":\"modelName\",\"input1\":[\"Determine whether someone is Chinese or American by their name\"]}",
                OBJECT_MAPPER.writeValueAsString(node));
        model.close();
    }

    @Test
    void testCustomParseResponse() {
        CustomModel customModel =
                new CustomModel(
                        "modelName",
                        "https://api.custom.com/v1/chat/completions",
                        new HashMap<>(),
                        new HashMap<>(),
                        "$.data[*].embedding",
                        1);
        List<List<Double>> lists =
                OBJECT_MAPPER.convertValue(
                        customModel.parseResponse(
                                "{\"created\":1725001256
                        new TypeReference<List<List<Double>>>() {});
        Assertions.assertEquals(2, lists.size());
        Assertions.assertEquals(2560, lists.get(0).size());
    }

    @Test
    void testBedrockTitanRequestJson() throws IOException, URISyntaxException {
        BedrockModel model =
                new BedrockModel(
                        "apikey",
                        "secret_key",
                        "us-east-1",
                        "http://bedrock.us-east-1.amazonaws.com",
                        "amazon.titan-embed-text-v1",
                        1536,
                        10);

        ObjectNode singleNode =
                model.createRequestForSingleInput(
                        "Determine whether someone is Chinese or American by their name");
        Assertions.assertEquals(
                "{\"inputText\":\"Determine whether someone is Chinese or American by their name\"}",
                OBJECT_MAPPER.writeValueAsString(singleNode));

        ObjectNode batchNode =
                model.createRequestForBatchInput(
                        new Object[] {"First text for embedding", "Second text for embedding"});
        Assertions.assertEquals(
                "{\"inputTexts\":[\"First text for embedding\",\"Second text for embedding\"]}",
                OBJECT_MAPPER.writeValueAsString(batchNode));

        model.close();
    }

    @Test
    void testBedrockCohereRequestJson() throws IOException, URISyntaxException {
        BedrockModel defaultModel =
                new BedrockModel(
                        "api_key",
                        "secret_key",
                        "us-east-1",
                        "http://bedrock.us-east-1.amazonaws.com",
                        "cohere.embed-english-v3",
                        1024,
                        10);

        ObjectNode defaultNode =
                defaultModel.createRequestForSingleInput(
                        "Determine whether someone is Chinese or American by their name");
        Assertions.assertEquals(
                "{\"texts\":[\"Determine whether someone is Chinese or American by their name\"],\"input_type\":\"search_document\"}",
                OBJECT_MAPPER.writeValueAsString(defaultNode));
        defaultModel.close();
        BedrockModel customModel =
                new BedrockModel(
                        "api_key",
                        "secret_key",
                        "us-east-1",
                        "cohere.embed-english-v3",
                        "http://bedrock.us-east-1.amazonaws.com",
                        1024,
                        10,
                        "search_query");

        ObjectNode singleNode =
                customModel.createRequestForSingleInput(
                        "Determine whether someone is Chinese or American by their name");
        Assertions.assertEquals(
                "{\"texts\":[\"Determine whether someone is Chinese or American by their name\"],\"input_type\":\"search_query\"}",
                OBJECT_MAPPER.writeValueAsString(singleNode));
        ObjectNode batchNode =
                customModel.createRequestForBatchInput(
                        new Object[] {"First text for embedding", "Second text for embedding"});
        Assertions.assertEquals(
                "{\"texts\":[\"First text for embedding\",\"Second text for embedding\"],\"input_type\":\"search_query\"}",
                OBJECT_MAPPER.writeValueAsString(batchNode));

        customModel.close();
    }
}
