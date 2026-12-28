import {Component,inject,OnInit} from '@angular/core';
import {FormsModule,NgForm} from '@angular/forms';
import {ActivatedRoute,RouterLink} from '@angular/router';
import {DatePipe} from '@angular/common';
import {TournamentService,errorMessage} from './tournament.service';
import {AuthService} from './auth.service';
import {Detail,Participation,MatchInput,Match,FORMATS,LEVELS,displayStatus,badgeClass,periodLabel,dateLabel,priceLabel,isoToday} from './models';
import {PhotoComponent} from './photo.component';
@Component({standalone:true,imports:[FormsModule,RouterLink,PhotoComponent,DatePipe],templateUrl:'./detail.component.html'})
export class DetailComponent implements OnInit{
 private api=inject(TournamentService);private route=inject(ActivatedRoute);auth=inject(AuthService);
 id=Number(this.route.snapshot.paramMap.get('id')); manage=Boolean(this.route.snapshot.data['manage']);
 data:Detail|null=null; participants:Participation[]=[];loading=true;busy=false;error='';notice='';
 tab:'info'|'calendar'|'results'|'ranking'|'teams'='info';
 formats=FORMATS;levels=LEVELS;displayStatus=displayStatus;badgeClass=badgeClass;periodLabel=periodLabel;dateLabel=dateLabel;priceLabel=priceLabel;
 matchForm:MatchInput={teamAId:null,teamBId:null,scheduledAt:'',round:'Poule A',court:''};
 scoreDraft:Record<number,{a:number|null;b:number|null}>={};
 ngOnInit(){this.load();}
 load(){
  this.loading=true;this.api.detail(this.id).subscribe({next:data=>{
   this.data=data;this.loading=false;
   this.scoreDraft=Object.fromEntries(data.matches.map(m=>[m.id,{a:m.scoreA,b:m.scoreB}]));
   if(!this.matchForm.scheduledAt)this.matchForm.scheduledAt=data.tournament.startDate+'T09:00';
   if(this.manage)this.api.participants(this.id).subscribe({next:p=>this.participants=p,error:e=>this.error=errorMessage(e)});
  },error:e=>{this.loading=false;this.error=errorMessage(e);}});
 }
 get canWithdraw(){const t=this.data?.tournament;return t?.status==='OUVERT'&&t.alreadyRegistered&&isoToday()<=t.registrationEnd&&isoToday()<t.startDate;}
 get canSchedule(){return this.manage&&['FERME','EN_COURS'].includes(this.data?.tournament.status||'');}
 get canScore(){return this.manage&&this.data?.tournament.status==='EN_COURS';}
 get results(){return this.data?.matches.filter(m=>m.scoreA!==null&&m.scoreB!==null)||[];}
 withdraw(){
  if(!confirm('Annuler votre inscription à ce tournoi ?'))return;
  this.busy=true;this.error='';this.api.withdraw(this.id).subscribe({next:()=>{this.notice='Inscription annulée.';this.busy=false;this.load();},error:e=>this.fail(e)});
 }
 addMatch(f:NgForm){
  if(f.invalid||this.busy||this.matchForm.teamAId===this.matchForm.teamBId)return;
  this.busy=true;this.error='';this.api.addMatch(this.id,this.matchForm).subscribe({next:()=>{this.notice='Match programmé.';this.busy=false;this.matchForm.teamAId=null;this.matchForm.teamBId=null;this.load();},error:e=>this.fail(e)});
 }
 scoreValid(m:Match){const s=this.scoreDraft[m.id];if(!s||s.a===null||s.b===null)return false;return s.a===2&&(s.b===0||s.b===1)||s.b===2&&(s.a===0||s.a===1);}
 saveScore(m:Match){
  if(!this.scoreValid(m))return;
  const s=this.scoreDraft[m.id];this.busy=true;this.error='';
  this.api.score(this.id,m.id,s.a!,s.b!).subscribe({next:()=>{this.notice='Résultat enregistré. Classement recalculé.';this.busy=false;this.load();},error:e=>this.fail(e)});
 }
 removeMatch(m:Match){if(!confirm('Supprimer ce match du calendrier ?'))return;this.busy=true;this.error='';this.api.deleteMatch(this.id,m.id).subscribe({next:()=>{this.notice='Match supprimé.';this.busy=false;this.load();},error:e=>this.fail(e)});}
 private fail(e:unknown){this.error=errorMessage(e);this.busy=false;}
}
