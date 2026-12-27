import {Component,inject,OnInit} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {RouterLink,ActivatedRoute} from '@angular/router';
import {TournamentService,errorMessage} from './tournament.service';
import {Tournament,FORMATS,LEVELS,formatKeys,levelKeys,displayStatus,badgeClass,periodLabel,priceLabel} from './models';
import {PhotoComponent} from './photo.component';
@Component({
 standalone:true,imports:[FormsModule,RouterLink,PhotoComponent],
 templateUrl:'./catalog.component.html'
})
export class CatalogComponent implements OnInit{
 private api=inject(TournamentService);
 mine=Boolean(inject(ActivatedRoute).snapshot.data['mine']);
 data:Tournament[]=[];loading=true;error='';query='';format='';level='';status='';
 formats=FORMATS;levels=LEVELS;formatKeys=formatKeys;levelKeys=levelKeys;
 badgeClass=badgeClass;displayStatus=displayStatus;periodLabel=periodLabel;priceLabel=priceLabel;
 ngOnInit(){this.load();}
 load(){this.loading=true;this.error='';
  (this.mine?this.api.mine():this.api.list()).subscribe({next:data=>{this.data=data;this.loading=false;},error:e=>{this.error=errorMessage(e);this.loading=false;}});
 }
 get filtered(){
  const q=this.query.trim().toLowerCase();
  return this.data.filter(t=>(!q||[t.name,t.clubName,t.city].some(s=>s.toLowerCase().includes(q)))&&(!this.format||t.format===this.format)&&(!this.level||t.level===this.level)&&(!this.status||(this.status==='OPEN'?t.registrationOpen:t.status===this.status))).sort((a,b)=>this.order(a)-this.order(b)||a.startDate.localeCompare(b.startDate));
 }
 private order(t:Tournament){return t.registrationOpen?0:t.status==='EN_COURS'?1:t.status==='OUVERT'?2:t.status==='FERME'?3:t.status==='TERMINE'?4:5;}
 reset(){this.query='';this.format='';this.level='';this.status='';}
}
