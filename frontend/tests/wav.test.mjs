import assert from 'node:assert/strict'
import test from 'node:test'
import { encodePcm16Wav } from '../src/modules/voice/wav.js'

test('encodes mono 16 kHz PCM as a valid RIFF WAV', async () => {
  const samples = Float32Array.from([-1, -0.5, 0, 0.5, 1])
  const audio = { sampleRate: 16000, length: samples.length, numberOfChannels: 1, getChannelData: () => samples }
  const wav = encodePcm16Wav(audio)
  const bytes = new DataView(await wav.arrayBuffer())

  assert.equal(wav.type, 'audio/wav')
  assert.equal(wav.size, 54)
  assert.equal(bytes.getUint32(24, true), 16000)
  assert.equal(bytes.getUint16(22, true), 1)
  assert.equal(bytes.getUint16(34, true), 16)
  assert.equal(bytes.getUint32(40, true), 10)
  assert.deepEqual(Array.from({ length: 5 }, (_, index) => bytes.getInt16(44 + index * 2, true)),
    [-32768, -16384, 0, 16383, 32767])
})

test('downsamples and mixes stereo channels into mono', async () => {
  const left = Float32Array.from([1, 1, 1, 1, 1, 1, 1, 1])
  const right = Float32Array.from([-1, -1, -1, -1, -1, -1, -1, -1])
  const audio = {
    sampleRate: 32000,
    length: left.length,
    numberOfChannels: 2,
    getChannelData: (index) => [left, right][index],
  }
  const wav = encodePcm16Wav(audio)
  const bytes = new DataView(await wav.arrayBuffer())

  assert.equal(wav.size, 52)
  assert.equal(bytes.getUint32(24, true), 16000)
  assert.deepEqual(Array.from({ length: 4 }, (_, index) => bytes.getInt16(44 + index * 2, true)), [0, 0, 0, 0])
})
