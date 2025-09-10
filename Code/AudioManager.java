import javax.sound.sampled.*;
import java.io.File;

public class AudioManager {
    private Clip backgroundClip;

    //plays background music
    public void playBGM(String filePath) {
        stopBGM(); 

        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(new File(filePath));
            backgroundClip = AudioSystem.getClip();
            backgroundClip.open(audio);
            backgroundClip.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception e) {
            System.err.println("damn");
        }
    }

    // stops background music
    public void stopBGM() {
        if (backgroundClip != null && backgroundClip.isRunning()) {
            backgroundClip.stop();
            backgroundClip.close();
        }
    }

    // plays Sound effect
    public void playEffect(String filePath) {
        try {
            AudioInputStream ais = AudioSystem.getAudioInputStream(new File(filePath));
            Clip soundEffectClip = AudioSystem.getClip();
            soundEffectClip.open(ais);
            soundEffectClip.start();

            //stop the sound effect
            soundEffectClip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    soundEffectClip.close();
                }
            });
        } catch (Exception e) {
            System.err.println("error :O");
        }
    }
}