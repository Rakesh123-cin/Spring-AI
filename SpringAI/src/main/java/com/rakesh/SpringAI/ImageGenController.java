package com.rakesh.SpringAI;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiImageModel;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;

@RestController
public class ImageGenController {

    private ChatClient chatClient;
    private OpenAiImageModel imageModel;

    public ImageGenController(ChatClient.Builder builder, OpenAiImageModel openAiImageModel)
    {
        this.chatClient = builder.build();
        this.imageModel = openAiImageModel;
    }

    @GetMapping(value="/image/{query}", produces = "text/plain")
    public byte[] genImage(@PathVariable String query)
    {

        ImagePrompt imagePrompt = new ImagePrompt(query, OpenAiImageOptions.builder()
                .quality("high")
                .height(1024)
                .width(1024)
                .build());
        ImageResponse imageResponse = imageModel.call(imagePrompt);

        //System.out.println(imageResponse);

        return Base64.getDecoder().decode(
                imageResponse.getResult().getOutput().getB64Json());
    }

    @PostMapping("/image/describe")
    public String descImage(@RequestParam String query, @RequestParam MultipartFile file)
    {
        return chatClient.prompt()
                .user(u->u.text(query)
                        .media(MimeTypeUtils.IMAGE_PNG,file.getResource()))
                .call()
                .content();

    }
}
