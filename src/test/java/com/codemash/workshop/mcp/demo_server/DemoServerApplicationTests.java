package com.codemash.workshop.mcp.demo_server;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DemoServerApplicationTests {

	@LocalServerPort
	int port;

	private final HttpClient http = HttpClient.newHttpClient();

	private String mcpPost(String jsonRpcBody) throws Exception {
		HttpRequest req = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/mcp"))
			.header("Content-Type", "application/json")
			.header("Accept", "application/json, text/event-stream")
			.POST(HttpRequest.BodyPublishers.ofString(jsonRpcBody))
			.build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
		assertThat(resp.statusCode()).isEqualTo(200);
		return resp.body();
	}

	@Test
	void d20McpAppToolAndResourceWorkEndToEnd() throws Exception {
		String init = mcpPost("""
			{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2025-03-26","capabilities":{},"clientInfo":{"name":"test","version":"1.0"}}}
			""");
		assertThat(init).contains("\"resources\"");
		assertThat(init).contains("\"tools\"");

		String toolsList = mcpPost("""
			{"jsonrpc":"2.0","id":2,"method":"tools/list","params":{}}
			""");
		assertThat(toolsList).contains("\"name\":\"roll_d20\"");
		assertThat(toolsList).contains("\"resourceUri\":\"ui://dice/d20.html\"");

		String resourcesList = mcpPost("""
			{"jsonrpc":"2.0","id":3,"method":"resources/list","params":{}}
			""");
		assertThat(resourcesList).contains("\"uri\":\"ui://dice/d20.html\"");
		assertThat(resourcesList).contains("\"mimeType\":\"text/html;profile=mcp-app\"");
		assertThat(resourcesList).contains("\"uri\":\"skill://arcane-smithing/SKILL.md\"");
		assertThat(resourcesList).contains("\"uri\":\"skill://arcane-smithing/references/materials.md\"");

		String resourceRead = mcpPost("""
			{"jsonrpc":"2.0","id":4,"method":"resources/read","params":{"uri":"ui://dice/d20.html"}}
			""");
		assertThat(resourceRead).contains("\"mimeType\":\"text/html;profile=mcp-app\"");
		assertThat(resourceRead).contains("D20 Dice Roller");

		String skillRead = mcpPost("""
			{"jsonrpc":"2.0","id":5,"method":"resources/read","params":{"uri":"skill://arcane-smithing/SKILL.md"}}
			""");
		assertThat(skillRead).contains("\"mimeType\":\"text/markdown\"");
		assertThat(skillRead).contains("Arcane Smithing Ritual");

		String materialsRead = mcpPost("""
			{"jsonrpc":"2.0","id":6,"method":"resources/read","params":{"uri":"skill://arcane-smithing/references/materials.md"}}
			""");
		assertThat(materialsRead).contains("mithril");

		String rollCall = mcpPost("""
			{"jsonrpc":"2.0","id":7,"method":"tools/call","params":{"name":"roll_d20","arguments":{}}}
			""");
		assertThat(rollCall).contains("Rolled a d20:");
		assertThat(rollCall).contains("\"structuredContent\"");
		assertThat(rollCall).contains("\"sides\":20");

		String forgeValid = mcpPost("""
			{"jsonrpc":"2.0","id":8,"method":"tools/call","params":{"name":"forge_weapon","arguments":{"baseMaterial":"mithril","enchantmentBonus":2}}}
			""");
		assertThat(forgeValid).contains("Weapon forged with mithril and enchantment bonus 2");

		String forgeInvalid = mcpPost("""
			{"jsonrpc":"2.0","id":9,"method":"tools/call","params":{"name":"forge_weapon","arguments":{"baseMaterial":"mithril","enchantmentBonus":99}}}
			""");
		assertThat(forgeInvalid).contains("out of range");
	}

}
