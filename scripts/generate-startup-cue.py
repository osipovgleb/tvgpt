#!/usr/bin/env python3
"""Reproduce TV GPT's public startup and resume cues from sine waves."""
import math
import struct
import wave
from pathlib import Path

RATE = 48000


def note(t, start, frequency, length=0.32):
    local = t - start
    if not 0 <= local < length:
        return 0.0
    attack = min(1.0, local / 0.012)
    tail = max(0.0, 1.0 - local / length) ** 2
    envelope = attack * tail
    phase = 2 * math.pi * frequency * local
    return envelope * (math.sin(phase) + 0.12 * math.sin(2 * phase))


def write_cue(destination, duration, mix):
    frames = bytearray()
    for i in range(round(RATE * duration)):
        frames.extend(struct.pack('<h', round(mix(i / RATE) * 32767)))
    with wave.open(str(destination), 'wb') as audio:
        audio.setnchannels(1)
        audio.setsampwidth(2)
        audio.setframerate(RATE)
        audio.writeframes(frames)

if __name__ == '__main__':
    assets = Path(__file__).resolve().parents[1] / 'app/assets'
    write_cue(assets / 'voice-start.wav', 0.48,
              lambda t: 0.24 * (note(t, 0, 660) + note(t, 0.16, 880)))
    write_cue(assets / 'voice-resume.wav', 0.245,
              lambda t: 0.43 * note(t, 0, 698.46, 0.18) + 0.32 * note(t, 0.075, 880, 0.17))
    print('Generated the public startup and resume cues.')
