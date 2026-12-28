import {Component,inject,OnInit} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {RouterLink} from '@angular/router';
import {TournamentService,errorMessage} from './tournament.service';
import {Tournament,Status,STATUSES,FORMATS,displayStatus,badgeClass,periodLabel,priceLabel,transitions} from './models';
@Component({standalone:true,imports:[FormsModule,RouterLink],templateUrl:'./manager.component.html'})
export class ManagerComponent implements OnInit{
 private api=inject(TournamentService);data:Tournament[]=[];loading=true;busy=false;error='';notice='';query='';
 statuses=STATUSES;formats=FORMATS;displayStatus=displayStatus;badgeClass=badgeClass;periodLabel=periodLabel;priceLabel=priceLabel;transitions=transitions;
 ngOnInit(){this.load();}
 load(){this.loading=true;this.api.manage().subscribe({next:data=>{this.data=data;this.loading=false;},error:e=>{this.error=errorMessage(e);this.loading=false;}});}
 get filtered(){const q=this.query.toLowerCase().trim();return this.data.filter(t=>[t.name,t.clubName,t.city].some(x=>x.toLowerCase().includes(q)));}
 get openCount(){return this.data.filter(t=>t.registrationOpen).length;}
 get currentCount(){return this.data.filter(t=>t.status==='EN_COURS').length;}
 get registrations(){return this.data.reduce((n,t)=>n+t.registered,0);}
 canEdit(t:Tournament){return ['BROUILLON','OUVERT','FERME'].includes(t.status);}
 change(t:Tournament,status:Status,select:HTMLSelectElement){
  select.value=t.status;
  if(status===t.status)return;
  if(status==='ANNULE'&&!confirm('Désactiver ce tournoi ? Les inscriptions resteront dans son historique.'))return;
  this.busy=true;this.error='';this.notice='';
  this.api.status(t.id,status).subscribe({next:updated=>{this.data=this.data.map(x=>x.id===updated.id?updated:x);this.busy=false;this.notice='Statut mis à jour.';},error:e=>{this.busy=false;this.error=errorMessage(e);}});
 }
 remove(t:Tournament){
  if(!confirm(t.status==='BROUILLON'?'Supprimer définitivement ce brouillon ?':'Désactiver ce tournoi et conserver son historique ?'))return;
  this.busy=true;this.error='';this.notice='';
  this.api.delete(t.id).subscribe({next:()=>{this.busy=false;this.notice=t.status==='BROUILLON'?'Brouillon supprimé.':'Tournoi désactivé.';this.load();},error:e=>{this.busy=false;this.error=errorMessage(e);}});
 }
}
