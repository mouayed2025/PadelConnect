import {inject,Injectable} from '@angular/core';
import {HttpClient,HttpErrorResponse} from '@angular/common/http';
import {Tournament,TournamentInput,Detail,Club,Participation,RegistrationInput,Status,MatchInput,Match} from './models';
import {config} from './config';

@Injectable({providedIn:'root'})
export class TournamentService{
 private http=inject(HttpClient); private base=config.apiBase;
 list(){return this.http.get<Tournament[]>(this.base);}
 manage(){return this.http.get<Tournament[]>(this.base+'/manage');}
 mine(){return this.http.get<Tournament[]>(this.base+'/mine');}
 clubs(){return this.http.get<Club[]>(this.base+'/clubs');}
 detail(id:number){return this.http.get<Detail>(this.base+'/'+id);}
 create(body:TournamentInput){return this.http.post<Tournament>(this.base,body);}
 update(id:number,body:TournamentInput){return this.http.put<Tournament>(this.base+'/'+id,body);}
 status(id:number,status:Status){return this.http.patch<Tournament>(this.base+'/'+id+'/status',{status});}
 delete(id:number){return this.http.delete<void>(this.base+'/'+id);}
 register(id:number,body:RegistrationInput){return this.http.post<Participation>(this.base+'/'+id+'/registrations',body);}
 withdraw(id:number){return this.http.delete<void>(this.base+'/'+id+'/registrations/me');}
 participants(id:number){return this.http.get<Participation[]>(this.base+'/'+id+'/registrations');}
 addMatch(id:number,body:MatchInput){return this.http.post<Match>(this.base+'/'+id+'/matches',body);}
 score(id:number,matchId:number,scoreA:number,scoreB:number){return this.http.patch<Match>(this.base+'/'+id+'/matches/'+matchId+'/score',{scoreA,scoreB});}
 deleteMatch(id:number,matchId:number){return this.http.delete<void>(this.base+'/'+id+'/matches/'+matchId);}
}
export function errorMessage(e:unknown):string {
 if(e instanceof HttpErrorResponse){
  if(e.error?.message)return String(e.error.message);
  if(e.status===0)return 'Impossible de joindre le service Tournois. Vérifiez que le serveur Java est démarré.';
  if(e.status===401)return 'Veuillez vous authentifier.';
  if(e.status===403)return 'Vous ne disposez pas des droits nécessaires.';
  if(e.status===404)return 'Tournoi introuvable.';
 }
 return 'Une erreur est survenue. Veuillez réessayer.';
}
