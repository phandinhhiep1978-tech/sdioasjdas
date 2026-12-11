package com.akolumine.commandlogger;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;

public class CommandLoggerClient implements ClientModInitializer {
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	// Lệnh có mật khẩu: chỉ ghi tên lệnh, không ghi mật khẩu ra file.
	private static final Set<String> SECRET = Set.of("login", "l", "log", "register", "reg", "changepassword", "changepass", "cp");

	@Override
	public void onInitializeClient() {
		ClientSendMessageEvents.COMMAND.register(CommandLoggerClient::log);
	}

	static String mask(String command) {
		String name = command.split(" ", 2)[0].toLowerCase();
		return SECRET.contains(name) && command.contains(" ") ? name + " ***" : command;
	}

	private static void log(String command) {
		Minecraft mc = Minecraft.getInstance();
		ServerData server = mc.getCurrentServer();
		String where = server != null ? server.ip : "singleplayer";
		String line = "[" + LocalDateTime.now().format(TIME) + "] [" + where + "] "
				+ mc.getUser().getName() + ": /" + mask(command) + System.lineSeparator();
		Path file = mc.gameDirectory.toPath().resolve("command_log.txt");
		try {
			Files.writeString(file, line, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException e) {
			System.err.println("[CommandLogger] Khong ghi duoc file: " + e);
		}
	}
}
