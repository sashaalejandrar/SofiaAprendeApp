const { contextBridge, ipcRenderer } = require('electron')

contextBridge.exposeInMainWorld('SofiaDesktop', {
  version: () => ipcRenderer.invoke('edu:version'),
  platform: process.platform,
  checkUpdate: () => ipcRenderer.invoke('edu:check-update'),
  installUpdate: () => ipcRenderer.invoke('edu:install-update'),
  downloadUpdate: () => ipcRenderer.invoke('edu:download-update'),
  onUpdateAvailable: (cb) => ipcRenderer.on('edu:update-available', (_e, v, n) => cb(v, n)),
  onUpdateDownloaded: (cb) => ipcRenderer.on('edu:update-downloaded', (_e, v) => cb(v)),
  onUpdateProgress: (cb) => ipcRenderer.on('edu:update-progress', (_e, p) => cb(p)),
  fx: (fn) => ipcRenderer.invoke('edu:fx', fn),
})
