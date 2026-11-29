const TARGET_RATE = 16000

export function encodePcm16Wav(audioBuffer, targetRate = TARGET_RATE) {
  const sourceRate = audioBuffer.sampleRate
  const sourceLength = audioBuffer.length
  const channels = Array.from({ length: audioBuffer.numberOfChannels }, (_, index) => audioBuffer.getChannelData(index))
  const outputLength = Math.floor(sourceLength * targetRate / sourceRate)
  const pcm = new ArrayBuffer(44 + outputLength * 2)
  const view = new DataView(pcm)
  const writeText = (offset, value) => {
    for (let index = 0; index < value.length; index += 1) view.setUint8(offset + index, value.charCodeAt(index))
  }

  writeText(0, 'RIFF')
  view.setUint32(4, 36 + outputLength * 2, true)
  writeText(8, 'WAVE')
  writeText(12, 'fmt ')
  view.setUint32(16, 16, true)
  view.setUint16(20, 1, true)
  view.setUint16(22, 1, true)
  view.setUint32(24, targetRate, true)
  view.setUint32(28, targetRate * 2, true)
  view.setUint16(32, 2, true)
  view.setUint16(34, 16, true)
  writeText(36, 'data')
  view.setUint32(40, outputLength * 2, true)

  for (let index = 0; index < outputLength; index += 1) {
    const sourcePosition = index * sourceRate / targetRate
    const left = Math.min(sourceLength - 1, Math.floor(sourcePosition))
    const right = Math.min(sourceLength - 1, left + 1)
    const fraction = sourcePosition - left
    let sample = 0
    for (const channel of channels) sample += channel[left] * (1 - fraction) + channel[right] * fraction
    sample /= channels.length
    const clipped = Math.max(-1, Math.min(1, sample))
    view.setInt16(44 + index * 2, clipped < 0 ? clipped * 0x8000 : clipped * 0x7fff, true)
  }

  return new Blob([pcm], { type: 'audio/wav' })
}

export async function toPcmWav(blob) {
  const AudioContextImpl = window.AudioContext || window.webkitAudioContext
  if (!AudioContextImpl) throw new Error('当前浏览器不支持音频转换，请更新浏览器后重试。')

  const context = new AudioContextImpl()
  try {
    const audio = await context.decodeAudioData(await blob.arrayBuffer())
    if (!audio.length || audio.duration > 600) throw new Error('录音时长无效，请缩短录音后重试。')
    return encodePcm16Wav(audio)
  } catch (error) {
    if (error instanceof Error && error.message.includes('录音时长')) throw error
    throw new Error('录音格式转换失败，请重新录音后重试。')
  } finally {
    await context.close().catch(() => {})
  }
}
