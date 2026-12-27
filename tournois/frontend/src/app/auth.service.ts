import {Injectable,inject,signal} from '@angular/core';
import {HttpInterceptorFn} from '@angular/common/http';
import {CanActivateFn,Router} from '@angular/router';
import {config} from './config';
export type DemoAccount='joueur'|'joueur2'|'gerant'|'autre-gerant';
export type Role='JOUEUR'|'GERANT'|'VISITEUR'|'ADMIN';
@Injectable({providedIn:'root'})
export class AuthService {
 readonly demoMode=config.demoMode;
 readonly account=signal<DemoAccount>(this.initialAccount());
 readonly role=signal<Role>(config.demoMode?(this.account().includes('gerant')?'GERANT':'JOUEUR'):'VISITEUR');
 private initialAccount():DemoAccount {
  const saved=config.demoMode?sessionStorage.getItem('padel-demo-account'):null;
  return ['joueur','joueur2','gerant','autre-gerant'].includes(saved||'')?saved as DemoAccount:'joueur';
 }
 private tokenProvider:()=>string|null=()=>null;
 setDemo(account:DemoAccount){
  if(!this.demoMode)return;
  sessionStorage.setItem('padel-demo-account',account);this.account.set(account);this.role.set(account.includes('gerant')?'GERANT':'JOUEUR');
 }
 // Point d'intégration du portail : lui fournir un fournisseur de token actualisé.
 setSession(role:Role,provider:()=>string|null){if(!this.demoMode){this.role.set(role);this.tokenProvider=provider;}}
 authHeader():string|null {
  if(this.demoMode)return 'Basic '+btoa(this.account()+':demo1234');
  const token=this.tokenProvider();return token?'Bearer '+token:null;
 }
}
export const authInterceptor:HttpInterceptorFn=(req,next)=>{
 const auth=inject(AuthService);const header=auth.authHeader();
 return next(header&&req.url.startsWith(config.apiBase)?req.clone({setHeaders:{Authorization:header}}):req);
};
export const managerGuard:CanActivateFn=()=>inject(AuthService).role()==='GERANT'||inject(Router).createUrlTree(['/tournois']);
export const playerGuard:CanActivateFn=()=>inject(AuthService).role()==='JOUEUR'||inject(Router).createUrlTree(['/tournois']);
