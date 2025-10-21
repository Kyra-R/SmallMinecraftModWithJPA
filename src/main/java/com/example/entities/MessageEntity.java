package com.example.entities;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "messages")
public class MessageEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private UUID uuid;

    private String text;

    public MessageEntity(UUID uuid, String text){
        this.uuid = uuid;
        this.text = text;
    }

    public MessageEntity() {

    }

}
