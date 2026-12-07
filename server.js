const express = require('express');
const path = require('path');
const app = express();
app.use(express.json({limit:'12mb'}));
app.use(express.static(path.join(__dirname,'public')));
const PORT=process.env.PORT||10000;
const state={startedAt:new Date().toISOString(),mirofish:!!process.env.MIROFISH_API_URL,groq:!!process.env.GROQ_API_KEY,gpt:!!process.env.OPENAI_API_KEY,tavily:!!process.env.TAVILY_API_KEY,whatsapp:!!(process.env.WHATSAPP_TOKEN&&process.env.WHATSAPP_PHONE_NUMBER_ID),canva:!!process.env.CANVA_ACCESS_TOKEN,heygen:!!process.env.HEYGEN_API_KEY,binance:true};
async function jsonFetch(url,opts={}){const r=await fetch(url,opts);const t=await r.text();let data;try{data=JSON.parse(t)}catch{data={raw:t}}if(!r.ok)throw new Error(data.error?.message||data.message||('HTTP '+r.status));return data}
app.get('/api/health',(req,res)=>res.json({ok:true,app:'BBR IA',creator:'Liedson Frank Cuna',providers:state}));
app.get('/api/config',(req,res)=>res.json({creator:'Liedson Frank Cuna',name:'BBR IA',providers:state,language:'pt'}));
async function askAI(messages,provider='auto'){
 let base,key,model;
 if((provider==='groq'||provider==='auto')&&process.env.GROQ_API_KEY){base='https://api.groq.com/openai/v1';key=process.env.GROQ_API_KEY;model=process.env.GROQ_MODEL||'llama-3.3-70b-versatile'}
 else if(process.env.OPENAI_API_KEY){base='https://api.openai.com/v1';key=process.env.OPENAI_API_KEY;model=process.env.OPENAI_MODEL||'gpt-4o-mini'}
 else throw new Error('Configura GROQ_API_KEY ou OPENAI_API_KEY no Render.');
 const d=await jsonFetch(base+'/chat/completions',{method:'POST',headers:{Authorization:'Bearer '+key,'Content-Type':'application/json'},body:JSON.stringify({model,messages,temperature:.65})});
 return {text:d.choices?.[0]?.message?.content||'Não foi possível gerar resposta.',provider:base.includes('groq')?'Groq':'GPT',model};
}
app.post('/api/chat',async(req,res)=>{try{const {message,history=[],provider='auto'}=req.body||{};if(!message)return res.status(400).json({error:'Mensagem vazia.'});const messages=[{role:'system',content:'És o BBR IA, assistente inteligente criado por Liedson Frank Cuna. Responde em português claro, ajuda com tarefas, programação e análise. Não afirmes que executaste ações externas sem confirmação. Nunca reveles raciocínio interno privado; podes resumir etapas e resultados.'},...history.filter(x=>['user','assistant'].includes(x.role)).slice(-12),{role:'user',content:String(message).slice(0,12000)}];const out=await askAI(messages,provider);res.json(out)}catch(e){res.status(503).json({error:e.message})}});
app.post('/api/search',async(req,res)=>{try{if(!process.env.TAVILY_API_KEY)throw new Error('TAVILY_API_KEY não configurada.');const d=await jsonFetch('https://api.tavily.com/search',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({api_key:process.env.TAVILY_API_KEY,query:req.body.query,search_depth:'basic',max_results:5})});res.json({results:d.results||[]})}catch(e){res.status(503).json({error:e.message})}});
app.post('/api/mirofish/simulate',async(req,res)=>{try{if(!process.env.MIROFISH_API_URL)throw new Error('MiroFish ainda não está ligado: falta implementar e configurar o endpoint do serviço MiroFish.');const url=process.env.MIROFISH_API_URL.replace(/\/$/,'');const d=await jsonFetch(url+(process.env.MIROFISH_SIMULATION_PATH||'/api/simulation'),{method:'POST',headers:{'Content-Type':'application/json',...(process.env.MIROFISH_API_KEY?{Authorization:'Bearer '+process.env.MIROFISH_API_KEY}:{})},body:JSON.stringify(req.body||{})});res.json(d)}catch(e){res.status(503).json({error:e.message,engine:'MiroFish'})}});
app.get('/webhook/whatsapp',(req,res)=>{const mode=req.query['hub.mode'],token=req.query['hub.verify_token'],challenge=req.query['hub.challenge'];if(mode==='subscribe'&&token&&token===process.env.WHATSAPP_VERIFY_TOKEN)return res.status(200).send(challenge);res.sendStatus(403)});
app.post('/webhook/whatsapp',async(req,res)=>{res.sendStatus(200);try{const msg=req.body?.entry?.[0]?.changes?.[0]?.value?.messages?.[0];if(!msg||msg.type!=='text'||!state.whatsapp)return;const reply=await askAI([{role:'system',content:'És o assistente de atendimento BBR IA. Responde de forma útil e breve em português.'},{role:'user',content:msg.text.body}]);await sendWhatsApp(msg.from,reply.text)}catch(e){console.error('WhatsApp webhook:',e.message)}});
async function sendWhatsApp(to,text){if(!state.whatsapp)throw new Error('Configura WHATSAPP_TOKEN e WHATSAPP_PHONE_NUMBER_ID.');return jsonFetch('https://graph.facebook.com/v22.0/'+process.env.WHATSAPP_PHONE_NUMBER_ID+'/messages',{method:'POST',headers:{Authorization:'Bearer '+process.env.WHATSAPP_TOKEN,'Content-Type':'application/json'},body:JSON.stringify({messaging_product:'whatsapp',to:String(to),type:'text',text:{body:String(text).slice(0,4000)}})})}
app.post('/api/whatsapp/send',async(req,res)=>{try{const {to,text}=req.body||{};if(!to||!text)return res.status(400).json({error:'Indica destinatário e mensagem.'});const result=await sendWhatsApp(to,text);res.json({ok:true,result})}catch(e){res.status(503).json({error:e.message})}});
app.post('/api/media/image',async(req,res)=>res.status(501).json({error:'Geração de imagem requer integração ativa com Canva ou outro fornecedor compatível. Configura as credenciais antes de ativar.'}));
app.post('/api/media/video',async(req,res)=>res.status(501).json({error:'Geração de vídeo requer uma chave HeyGen e integração de API.'}));
app.get('*',(req,res)=>res.sendFile(path.join(__dirname,'public','index.html')));
app.listen(PORT,'0.0.0.0',()=>console.log('BBR IA on port '+PORT));
