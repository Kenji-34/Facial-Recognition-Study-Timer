package com.studytimer.speech;

import com.sun.speech.freetts.Voice;
import com.sun.speech.freetts.VoiceManager;

import java.util.ArrayList;

public class TextToSpeechController {
    private static VoiceManager voiceManager = VoiceManager.getInstance();

    public static ArrayList<String> getVoices() {
        System.setProperty("freetts.voices",
                "com.sun.speech.freetts.en.us.cmu_us_kal.KevinVoiceDirectory");

        ArrayList<String> voices = new ArrayList<>();
        for(Voice voice : voiceManager.getVoices()){
            voices.add(voice.getName());
        }

        return voices;
    }

    // Changes the speed that the voice speaks at (lower = slower, higher = faster)
    public static ArrayList<String> getSpeedRates() {
        ArrayList<String> speedRates = new ArrayList<>();
        speedRates.add("140");
        speedRates.add("170");
        speedRates.add("200");
        speedRates.add("100");
        speedRates.add("60");
        return speedRates;
    }

    public static ArrayList<String> getVolumeLevels() {
        ArrayList<String> volumeLevels = new ArrayList<>();
        for(int i = 0; i <= 10; i++){
            volumeLevels.add(Integer.toString(i));
        }
        return volumeLevels;
    }

    public static void speak(String message, String voiceType, String rate, String volume) {
        System.setProperty("freetts.voices",
                "com.sun.speech.freetts.en.us.cmu_us_kal.KevinVoiceDirectory");

        Voice voice = voiceManager.getVoice(voiceType);
        if (voice == null) {
            System.err.println("Cannot find voice: " + voiceType);
            return;
        }

        if (voice.isLoaded()) {
            voice.deallocate();
        }

            voice.allocate();
            voice.setRate(Integer.parseInt(rate));
            voice.setVolume(Integer.parseInt(volume));
            voice.speak(message);
            voice.deallocate();

        // allocate the resources for the voice
        voice.allocate();

        // set the speed at which the text will be spoken (words per minute)
        voice.setRate(Integer.parseInt(rate));

        // set the volume (0-10)
        voice.setVolume(Integer.parseInt(volume));

        // convert text to speech
        voice.speak(message);

        // deallocate the resources when done
        voice.deallocate();
    }
}
