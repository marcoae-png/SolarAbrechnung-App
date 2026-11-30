const CACHE = 'easee-shell-v2';
const APP_PATH = '/SolarAbrechnung-App/easee-index.html';
const SHELL = [APP_PATH, '/SolarAbrechnung-App/easee-manifest.webmanifest', '/SolarAbrechnung-App/easee-icon-192.png', '/SolarAbrechnung-App/easee-icon-512.png'];
self.addEventListener('install', event => {
  event.waitUntil(caches.open(CACHE).then(cache => cache.addAll(SHELL)).then(() => self.skipWaiting()));
});
self.addEventListener('activate', event => {
  event.waitUntil(caches.keys().then(keys => Promise.all(keys.filter(key => key.startsWith('easee-shell-') && key !== CACHE).map(key => caches.delete(key)))).then(() => self.clients.claim()));
});
self.addEventListener('fetch', event => {
  const url = new URL(event.request.url);
  if (event.request.method !== 'GET' || url.origin !== self.location.origin) return;
  if (url.pathname === APP_PATH) {
    event.respondWith(fetch(event.request).then(response => {
      if (response.ok) caches.open(CACHE).then(cache => cache.put(APP_PATH, response.clone()));
      return response;
    }).catch(() => caches.match(APP_PATH)));
  }
});
