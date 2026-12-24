import request from '@/utils/request'

// 语音合成API
export function fetchTtsAudio(text) {
  return request({
    url: '/api/tts',
    method: 'post',
    data: { text },
    responseType: 'arraybuffer',
  });
}
 