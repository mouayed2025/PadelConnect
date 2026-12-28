export type Format = 'POULES'|'ELIMINATION_DIRECTE'|'MIXTE';
export type Level = 'TOUS'|'DEBUTANT'|'INTERMEDIAIRE'|'AVANCE';
export type Status = 'BROUILLON'|'OUVERT'|'FERME'|'EN_COURS'|'TERMINE'|'ANNULE';
export interface Club {id:number;name:string;city:string}
export interface TournamentInput {
 name:string;clubId:number|null;registrationStart:string;registrationEnd:string;
 startDate:string;endDate:string;format:Format;level:Level;capacity:number;fee:number;
 conditions:string;rules:string;description:string;imageUrl:string;
}
export interface Tournament extends Omit<TournamentInput,'clubId'> {
 id:number;clubId:number;clubName:string;city:string;registered:number;status:Status;registrationOpen:boolean;alreadyRegistered:boolean;
}
export interface Team {id:number;teamName:string}
export interface Participation extends Team{partnerName:string;level:Level;registeredAt:string}
export interface Match {id:number;teamAId:number;teamA:string;teamBId:number;teamB:string;scheduledAt:string;round:string;court:string;scoreA:number|null;scoreB:number|null}
export interface Ranking {rank:number;teamId:number;teamName:string;played:number;wins:number;losses:number;setsDifference:number;points:number}
export interface Detail {tournament:Tournament;teams:Team[];matches:Match[];ranking:Ranking[]}
export interface RegistrationInput {teamName:string;partnerName:string;level:Level;accepted:boolean}
export interface MatchInput {teamAId:number|null;teamBId:number|null;scheduledAt:string;round:string;court:string}
export const FORMATS:Record<Format,string>={POULES:'Poules',ELIMINATION_DIRECTE:'Élimination directe',MIXTE:'Mixte'};
export const LEVELS:Record<Level,string>={TOUS:'Tous niveaux',DEBUTANT:'Débutant',INTERMEDIAIRE:'Intermédiaire',AVANCE:'Avancé'};
export const STATUSES:Record<Status,string>={BROUILLON:'Brouillon',OUVERT:'Inscriptions ouvertes',FERME:'Inscriptions fermées',EN_COURS:'En cours',TERMINE:'Terminé',ANNULE:'Annulé'};
export const formatKeys=Object.keys(FORMATS) as Format[];
export const levelKeys=Object.keys(LEVELS) as Level[];
export const statusKeys=Object.keys(STATUSES) as Status[];
export function isoToday(addDays=0){
 const d=new Date();d.setDate(d.getDate()+addDays);
 return new Intl.DateTimeFormat('en-CA',{timeZone:'Africa/Tunis',year:'numeric',month:'2-digit',day:'2-digit'}).format(d);
}
export function dateLabel(date:string,month:'short'|'long'='short'){
 return new Intl.DateTimeFormat('fr-TN',{day:'numeric',month,year:'numeric',timeZone:'UTC'}).format(new Date(date.slice(0,10)+'T00:00:00Z'));
}
export function periodLabel(a:string,b:string){return a===b?dateLabel(a):dateLabel(a)+' – '+dateLabel(b);}
export const priceLabel=(n:number)=>new Intl.NumberFormat('fr-TN',{maximumFractionDigits:3}).format(n)+' DT';
export function displayStatus(t:Tournament):string {
 if(t.status==='OUVERT'&&t.registered>=t.capacity)return 'Complet';
 if(t.status==='OUVERT'&&!t.registrationOpen)return t.registrationStart>isoToday()?'Bientôt ouvert':'Inscriptions fermées';
 return STATUSES[t.status];
}
export function badgeClass(t:Tournament):string{
 if(t.status==='OUVERT'&&t.registrationOpen)return 'success';
 if(t.status==='EN_COURS')return 'blue';
 if(t.status==='ANNULE')return 'danger';
 if(t.status==='OUVERT'&&t.registered>=t.capacity)return 'amber';
 return 'neutral';
}
export const transitions:Record<Status,Status[]>={BROUILLON:['OUVERT','ANNULE'],OUVERT:['FERME','ANNULE'],FERME:['OUVERT','EN_COURS','ANNULE'],EN_COURS:['TERMINE','ANNULE'],TERMINE:[],ANNULE:[]};
