package local.tvgpt.assistant;

import android.content.Context;
import android.media.*;
import android.os.Handler;
import android.os.Looper;
import java.io.DataInputStream;
import java.io.IOException;

final class SessionSounds {
  private static android.content.res.AssetFileDescriptor startupSound(Context context)
      throws java.io.IOException {
    try {
      return context.getAssets().openFd("voice-start.ogg");
    } catch (java.io.FileNotFoundException absent) {
      return context.getAssets().openFd("voice-start.wav");
    }
  }

  static void ready(Context context) {
    MediaPlayer player = new MediaPlayer();
    try (android.content.res.AssetFileDescriptor source = startupSound(context)) {
      player.setAudioAttributes(
          new AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_ASSISTANT)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build());
      player.setDataSource(source.getFileDescriptor(), source.getStartOffset(), source.getLength());
      player.setVolume(.7f, .7f);
      player.setOnPreparedListener(MediaPlayer::start);
      player.setOnCompletionListener(MediaPlayer::release);
      player.setOnErrorListener(
          (p, what, extra) -> {
            p.release();
            return true;
          });
      player.prepareAsync();
    } catch (Exception e) {
      player.release();
      android.util.Log.w("TVGPTAudio", "Voice cue unavailable: " + e.getClass().getSimpleName());
    }
  }

  static void microphoneResumed(Context context) {
    AudioTrack track = null;
    try (android.content.res.AssetFileDescriptor asset =
            context.getAssets().openFd("voice-resume.wav");
        DataInputStream input = new DataInputStream(asset.createInputStream())) {
      // The bundled cue generator writes a 44-byte PCM WAV header.
      byte[] pcm = new byte[(int) asset.getLength() - 44];
      input.skipBytes(44);
      input.readFully(pcm);
      track =
          new AudioTrack.Builder()
              .setAudioAttributes(
                  new AudioAttributes.Builder()
                      .setLegacyStreamType(AudioManager.STREAM_MUSIC)
                      .build())
              .setAudioFormat(
                  new AudioFormat.Builder()
                      .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                      .setSampleRate(48000)
                      .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                      .build())
              .setTransferMode(AudioTrack.MODE_STATIC)
              .setBufferSizeInBytes(pcm.length)
              .build();
      if (track.write(pcm, 0, pcm.length) != pcm.length)
        throw new IllegalStateException("Incomplete chime buffer");
      track.play();
      new Handler(Looper.getMainLooper()).postDelayed(track::release, 500);
      android.util.Log.i("TVGPTAudio", "Resume chime PCM started on media stream");
    } catch (IOException | RuntimeException e) {
      if (track != null) track.release();
      android.util.Log.w("TVGPTAudio", "Resume chime unavailable: " + e.getClass().getSimpleName());
    }
  }
}
