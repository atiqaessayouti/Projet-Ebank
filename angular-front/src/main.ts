import { Component, inject, OnInit } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import Keycloak from 'keycloak-js';
const kc = new Keycloak({url:'http://localhost:8080',realm:'ebank',clientId:'ebank-angular'});
interface Credit { reference:string; clientId:string; amount:number; duration:number; channel:string; status:string; createdAt:string; decidedAt:string|null; reason:string|null; }
interface Notification { eventId:string; reference:string; status:string; reason:string; createdAt:string; }
interface Dashboard {pending:number;accepted:number;refused:number;averageHours:number;}
const credit='/credit-service/api', notification='/notification-service/api/client/notifications';
async function api<T>(path:string, method='GET', body?:unknown):Promise<T>{await kc.updateToken(30);const res=await fetch(path,{method,headers:{Authorization:'Bearer '+kc.token,'Content-Type':'application/json'},body:body===undefined?undefined:JSON.stringify(body)});if(!res.ok){throw new Error('API : '+res.status+' '+res.statusText);}return res.json() as Promise<T>;}
@Component({selector:'app-root',standalone:true,imports:[CommonModule,FormsModule],templateUrl:'./app.html'})
class App implements OnInit {
  client=kc.hasRealmRole('CLIENT'); advisor=kc.hasRealmRole('CONSEILLER'); username=kc.tokenParsed?.['preferred_username']??'';
  amount:number|null=null;duration:number|null=null;confirmDeposit=false;busy=false;message='';error='';code='';linked=false;credits:Credit[]=[];notifications:Notification[]=[];dashboard:Dashboard={pending:0,accepted:0,refused:0,averageHours:0};from='';to='';reasons:Record<string,string>={};
  ngOnInit(){void this.refresh();} logout(){void kc.logout({redirectUri:'http://localhost:4200'});}
  label(s:string){return ({EN_ATTENTE:'En attente',ACCEPTEE:'Acceptée',REFUSEE:'Refusée'} as Record<string,string>)[s]??s;}
  period(){const p=new URLSearchParams();if(this.from)p.set('from',new Date(this.from+'T00:00:00').toISOString());if(this.to){const d=new Date(this.to+'T00:00:00');d.setDate(d.getDate()+1);p.set('to',d.toISOString());}return p.size?'?'+p.toString():'';}
  async run(fn:()=>Promise<void>){if(this.busy)return;this.busy=true;this.error='';try{await fn();}catch(e){this.error=e instanceof Error?e.message:String(e);}finally{this.busy=false;}}
  async load(){if(this.client){this.credits=await api<Credit[]>(credit+'/client/credits');this.linked=(await api<{linked:boolean}>(credit+'/client/telegram')).linked;try{this.notifications=await api<Notification[]>(notification);}catch(e){this.error='Notifications temporairement indisponibles.';}}else if(this.advisor){const p=this.period();[this.credits,this.dashboard]=await Promise.all([api<Credit[]>(credit+'/advisor/credits'+p),api<Dashboard>(credit+'/advisor/dashboard'+p)]);}}
  refresh(){return this.run(()=>this.load());}
  review(){this.message='';this.confirmDeposit=true;}
  submit(){return this.run(async()=>{if(!this.confirmDeposit)return;const x=await api<Credit>(credit+'/client/credits','POST',{amount:this.amount,duration:this.duration});this.message='Demande déposée : '+x.reference;this.confirmDeposit=false;this.amount=null;this.duration=null;await this.load();});}
  linkCode(){return this.run(async()=>{this.code=(await api<{code:string}>(credit+'/client/telegram/code','POST')).code;});}
  decide(c:Credit,status:string){return this.run(async()=>{await api<Credit>(credit+'/advisor/credits/'+encodeURIComponent(c.reference)+'/decision','POST',{status,reason:this.reasons[c.reference]});this.message='Décision enregistrée : '+c.reference;await this.load();});}
}
kc.init({onLoad:'login-required',pkceMethod:'S256',checkLoginIframe:false}).then(()=>bootstrapApplication(App)).catch(()=>{document.body.textContent='Connexion impossible. Vérifiez Keycloak sur localhost:8080.';});
