package com.reajason.javaweb.memshell.shelltool.behinder;

import com.reajason.javaweb.InvalidInputException;
import com.reajason.javaweb.Server;
import com.reajason.javaweb.memshell.ShellTool;
import com.reajason.javaweb.memshell.ShellType;
import com.reajason.javaweb.memshell.config.ShellConfig;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BehinderGeneratorTest {

    @Test
    void customProtocolUsesGzipBase64TemplateWithoutPass() {
        byte[] bytes = generate(ShellType.FILTER, BehinderConfig.Protocol.CUSTOM);
        String constantPool = new String(bytes, StandardCharsets.ISO_8859_1);
        assertTrue(constantPool.contains("java/util/zip/GZIPInputStream"), "custom template should ungzip the payload");
        assertFalse(constantPool.contains("javax/crypto/Cipher"), "custom template should not use AES");
    }

    @Test
    void customProtocolMapsServletAndListenerTemplates() {
        assertTrue(new String(generate(ShellType.SERVLET, BehinderConfig.Protocol.CUSTOM), StandardCharsets.ISO_8859_1)
                .contains("javax/servlet/Servlet"));
        assertTrue(new String(generate(ShellType.LISTENER, BehinderConfig.Protocol.CUSTOM), StandardCharsets.ISO_8859_1)
                .contains("javax/servlet/ServletContextListener"));
    }

    @Test
    void jakartaCustomProtocolIsRelocated() {
        String constantPool = new String(generate(ShellType.JAKARTA_FILTER, BehinderConfig.Protocol.CUSTOM),
                StandardCharsets.ISO_8859_1);
        assertTrue(constantPool.contains("jakarta/servlet/"));
        assertFalse(constantPool.contains("javax/servlet/"));
    }

    @Test
    void customProtocolRejectsUnsupportedShellTypes() {
        assertThrows(InvalidInputException.class, () -> generate(ShellType.VALVE, BehinderConfig.Protocol.CUSTOM));
        assertThrows(InvalidInputException.class, () -> generate(ShellType.WEBSOCKET, BehinderConfig.Protocol.CUSTOM));
    }

    @Test
    void defaultProtocolUsesAesTemplate() {
        byte[] bytes = generate(ShellType.FILTER, BehinderConfig.Protocol.AES);
        String constantPool = new String(bytes, StandardCharsets.ISO_8859_1);
        assertTrue(constantPool.contains("javax/crypto/Cipher"));
        assertFalse(constantPool.contains("java/util/zip/GZIPInputStream"));
    }

    private String templateName(String shellType) {
        if (shellType.contains("Filter")) {
            return BehinderFilter.class.getName();
        } else if (shellType.contains("Servlet")) {
            return BehinderServlet.class.getName();
        } else if (shellType.contains("Listener")) {
            return BehinderListener.class.getName();
        }
        return BehinderFilter.class.getName();
    }

    private byte[] generate(String shellType, BehinderConfig.Protocol protocol) {
        ShellConfig shellConfig = ShellConfig.builder()
                .server(Server.Tomcat)
                .shellTool(ShellTool.Behinder)
                .shellType(shellType)
                .targetJreVersion(52)
                .build();
        BehinderConfig config = BehinderConfig.builder()
                .shellTemplateClassName(templateName(shellType))
                .shellClassName("com.example.BehinderTestShell")
                .protocol(protocol)
                .headerName("User-Agent")
                .headerValue("test")
                .build();
        return new BehinderGenerator(shellConfig, config).getBytes();
    }
}
