package com.example;



import com.example.entities.MessageEntity;
import com.example.network.MessagePayload;
import com.example.protobuf.MessageOuterClass;


import com.example.repository.MessageRepository;
import com.example.repository.SpringConfig;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;


import java.util.UUID;
import java.util.concurrent.CompletableFuture;


public class TestMod implements ModInitializer {
	public static final String MOD_ID = "testmod";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);



	@Override
	public void onInitialize() {
		System.out.println("===========SERVER SIDE INIT==================");
		PayloadTypeRegistry.playC2S().register(MessagePayload.TYPE, MessagePayload.CODEC);

		try {
			Class.forName("org.postgresql.Driver");
		} catch (ClassNotFoundException e) {
			throw new RuntimeException(e);
		}

		AnnotationConfigApplicationContext springContext = new AnnotationConfigApplicationContext(SpringConfig.class);

		MessageRepository repository = springContext.getBean(MessageRepository.class);



		ServerPlayNetworking.registerGlobalReceiver(
				MessagePayload.TYPE,
				(payload, context) -> {
					byte[] data = payload.data();
					UUID playerUuid = context.player().getGameProfile().getId();

					CompletableFuture.runAsync(() -> {
						try {

							System.out.println("Got the message from player " + playerUuid);


							MessageOuterClass.Message message = MessageOuterClass.Message.parseFrom(data);

							String text = message.getText();


							MessageEntity messageToSave = new MessageEntity(playerUuid, text);


							repository.save(messageToSave);

							System.out.println("Saving message from player " + playerUuid + ": " + text);

						} catch (Exception e) {
							e.printStackTrace();
						}
					});


							}
					);

		LOGGER.info("Hello Fabric world!");
	}

}