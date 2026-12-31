const AD='butce-1',DOSYA=['./','index.html','manifest.webmanifest','simge-180.png','simge-192.png','simge-512.png'];
self.addEventListener('install',e=>e.waitUntil(caches.open(AD).then(c=>c.addAll(DOSYA)).then(()=>self.skipWaiting())));
self.addEventListener('activate',e=>e.waitUntil(caches.keys().then(k=>Promise.all(k.filter(x=>x.startsWith('butce-')&&x!==AD).map(x=>caches.delete(x)))).then(()=>self.clients.claim())));
self.addEventListener('fetch',e=>{if(e.request.method!=='GET'||new URL(e.request.url).origin!==location.origin)return;
 e.respondWith(caches.open(AD).then(async c=>{const v=await c.match(e.request,{ignoreSearch:true}),a=fetch(e.request).then(y=>{if(y.ok)c.put(e.request,y.clone());return y});if(v){e.waitUntil(a.catch(()=>{}));return v}return a}))});
