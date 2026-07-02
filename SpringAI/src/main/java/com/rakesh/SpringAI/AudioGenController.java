package com.rakesh.SpringAI;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.audio.tts.TextToSpeechResponse;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.ai.openai.OpenAiAudioSpeechOptions;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionOptions;
import org.springframework.ai.openai.api.OpenAiAudioApi;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class AudioGenController {

    private OpenAiAudioTranscriptionModel audioTranscriptionModel;
    private OpenAiAudioSpeechModel  audioSpeechModel;

    public AudioGenController(OpenAiAudioTranscriptionModel audioModel, OpenAiAudioSpeechModel audioSpeechModel)
    {
        this.audioTranscriptionModel=audioModel;
        this.audioSpeechModel=audioSpeechModel;
    }

    @PostMapping("/api/stt")
    public String speechToText(@RequestParam MultipartFile file)
    {
        OpenAiAudioTranscriptionOptions options = OpenAiAudioTranscriptionOptions.builder()
                .language("es")
                .responseFormat(OpenAiAudioApi.TranscriptResponseFormat.SRT)
                .build();

        AudioTranscriptionPrompt prompt = new AudioTranscriptionPrompt(file.getResource(),options);
        AudioTranscriptionResponse response = audioTranscriptionModel.call(prompt);

        return response.getResult().getOutput();
    }

    @PostMapping("/api/tts")
    public byte[] textToSpeech(@RequestParam String text)
    {
        OpenAiAudioSpeechOptions options = OpenAiAudioSpeechOptions.builder()
                .speed(1.25d)
                .voice(OpenAiAudioApi.SpeechRequest.Voice.ECHO)
                .build();

        TextToSpeechPrompt prompt = new TextToSpeechPrompt(text,options);
        TextToSpeechResponse response = audioSpeechModel.call(prompt);

        return response.getResult().getOutput();
    }
}
