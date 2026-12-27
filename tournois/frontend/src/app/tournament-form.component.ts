import {Component,inject,OnInit} from '@angular/core';
import {FormsModule,NgForm} from '@angular/forms';
import {ActivatedRoute,Router,RouterLink} from '@angular/router';
import {forkJoin} from 'rxjs';
import {TournamentService,errorMessage} from './tournament.service';
import {TournamentInput,Club,FORMATS,LEVELS,formatKeys,levelKeys,isoToday} from './models';
@Component({standalone:true,imports:[FormsModule,RouterLink],templateUrl:'./tournament-form.component.html'})
export class TournamentFormComponent implements OnInit{
 private api=inject(TournamentService);private router=inject(Router);
 id=Number(inject(ActivatedRoute).snapshot.paramMap.get('id'))||null;
 clubs:Club[]=[]; loading=true;saving=false;error='';registered=0;
 formats=FORMATS;levels=LEVELS;formatKeys=formatKeys;levelKeys=levelKeys;today=isoToday();
 model:TournamentInput={name:'',clubId:null,registrationStart:isoToday(),registrationEnd:isoToday(13),startDate:isoToday(14),endDate:isoToday(15),format:'POULES',level:'TOUS',capacity:16,fee:60,conditions:'',rules:'',description:'',imageUrl:''};
 ngOnInit(){
  if(this.id)forkJoin({clubs:this.api.clubs(),detail:this.api.detail(this.id)}).subscribe({
   next:({clubs,detail})=>{this.clubs=clubs;const t=detail.tournament;this.registered=t.registered;
    const {name,clubId,registrationStart,registrationEnd,startDate,endDate,format,level,capacity,fee,conditions,rules,description,imageUrl}=t;
    this.model={name,clubId,registrationStart,registrationEnd,startDate,endDate,format,level,capacity,fee,conditions,rules,description,imageUrl};this.loading=false;},
   error:e=>{this.error=errorMessage(e);this.loading=false;}
  });
  else this.api.clubs().subscribe({next:clubs=>{this.clubs=clubs;this.loading=false;if(clubs.length===1)this.model.clubId=clubs[0].id;},error:e=>{this.error=errorMessage(e);this.loading=false;}});
 }
 get dateError(){
  const m=this.model;if(m.registrationEnd<m.registrationStart)return "La date limite doit suivre l'ouverture des inscriptions.";
  if(m.startDate<m.registrationEnd)return "Le tournoi doit commencer après la fin des inscriptions.";
  if(m.endDate<m.startDate)return 'La date de fin doit suivre la date de début.';
  if(!this.id&&m.startDate<this.today)return 'La date de début ne peut pas être passée.';
  return '';
 }
 save(form:NgForm){
  if(form.invalid||this.dateError||this.saving)return;
  this.saving=true;this.error='';
  (this.id?this.api.update(this.id,this.model):this.api.create(this.model)).subscribe({
   next:()=>this.router.navigate(['/gestion-tournois']),error:e=>{this.error=errorMessage(e);this.saving=false;}
  });
 }
}
