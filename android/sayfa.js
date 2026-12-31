// Telefon sayfasını (../index.html) uygulamaya uyarlar.
const fs=require('fs');let s=fs.readFileSync('../index.html','utf8').replace(/\r\n/g,'\n');
const r=(a,b)=>{if(s.split(a).length!==2)throw Error('Bulunamadı: '+a);s=s.split(a).join(b)};
r('<link rel="manifest" href="manifest.webmanifest"><link rel="apple-touch-icon" href="simge-180.png"><link rel="icon" href="simge-192.png">\n','');
r("if('serviceWorker'in navigator&&location.protocol.startsWith('http'))navigator.serviceWorker.register('sw.js').catch(()=>{});\n",'');
const i=s.indexOf("else if(d.is==='yedek'){"),j=s.indexOf("else if(d.is==='yukle')");if(i<0||j<i)throw Error('yedek');
s=s.slice(0,i)+"else if(d.is==='yedek')Telefon.yedek('butce-yedek-'+new Date().toLocaleDateString('sv')+'.json',JSON.stringify(S,null,1));\n "+s.slice(j);
r('Tarayıcı kayıt yapmaya','Telefon kayıt yapmaya');
r('\nciz();\n</script>',"\nfunction geri(){if(sayfa==='ay')return false;sayfa='ay';ciz();scrollTo(0,0);return true}\nciz();\n</script>");
fs.mkdirSync('assets',{recursive:true});fs.writeFileSync('assets/index.html',s);
