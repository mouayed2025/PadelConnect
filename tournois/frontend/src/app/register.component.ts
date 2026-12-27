import {Component,inject,OnInit} from '@angular/core';
import {FormsModule,NgForm} from '@angular/forms';
import {ActivatedRoute,RouterLink} from '@angular/router';
import {TournamentService,errorMessage} from './tournament.service';
import {Tournament,RegistrationInput,LEVELS,levelKeys,FORMATS,periodLabel,priceLabel} from './models';
import {PhotoComponent} from './photo.component';
@Component({standalone:true,imports:[FormsModule,RouterLink,PhotoComponent],templateUrl:'./register.component.html'})
export class RegisterComponent implements OnInit{
 private api=inject(TournamentService);id=Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));
 t:Tournament|null=null; loading=true;error='';saving=false;success=false;
 model:RegistrationInput={teamName:'',partnerName:'',level:'INTERMEDIAIRE',accepted:false};
 levels=LEVELS;levelKeys=levelKeys.filter(x=>x!=='TOUS');formats=FORMATS;periodLabel=periodLabel;priceLabel=priceLabel;
 ngOnInit(){this.api.detail(this.id).subscribe({next:d=>{this.t=d.tournament;this.loading=false;if(this.t.level!=='TOUS')this.model.level=this.t.level;},error:e=>{this.loading=false;this.error=errorMessage(e);}});}
 get levelValid(){return this.t?.level==='TOUS'||this.model.level===this.t?.level;}
 submit(form:NgForm){
  if(!this.t?.registrationOpen||this.t.alreadyRegistered||form.invalid||!this.levelValid||!this.model.accepted||this.saving)return;
  this.saving=true;this.error='';
  this.api.register(this.id,this.model).subscribe({next:()=>{this.success=true;this.saving=false;},error:e=>{this.error=errorMessage(e);this.saving=false;}});
 }
}
