import {Component,inject} from '@angular/core';
import {Router,RouterLink,RouterLinkActive,RouterOutlet} from '@angular/router';
import {AuthService,DemoAccount} from './auth.service';
@Component({
 selector:'app-root',standalone:true,imports:[RouterLink,RouterLinkActive,RouterOutlet],
 template:`
 <header class="navbar">
  <div class="nav-inner">
   <a class="brand" routerLink="/tournois" aria-label="PadelConnect, catalogue"><span class="brand-mark" aria-hidden="true">◉</span><span>Padel<span class="lime">Connect</span></span></a>
   <nav aria-label="Navigation principale">
    <a routerLink="/tournois" routerLinkActive="active">Tournois</a>
    @if(auth.role()==='JOUEUR'){<a routerLink="/mes-tournois" routerLinkActive="active">Mes tournois</a>}
    @if(auth.role()==='GERANT'){<a routerLink="/gestion-tournois" routerLinkActive="active">Gestion des tournois</a>}
   </nav>
   @if(auth.demoMode){
    <div class="demo-account"><label for="profile">Démo</label>
     <select id="profile" [value]="auth.account()" (change)="switchRole($any($event.target).value)">
      <option value="joueur">Joueur</option><option value="joueur2">Joueur 2</option><option value="gerant">Gérant</option><option value="autre-gerant">Autre club</option>
     </select></div>
   }
  </div>
 </header>
 <main class="container"><router-outlet /></main>
 <footer>PadelConnect <span>·</span> Réservez. Jouez. Connectez-vous.</footer>
 `
})
export class AppComponent{
 auth=inject(AuthService);router=inject(Router);
 switchRole(v:DemoAccount){this.auth.setDemo(v);
  // Forcer un rechargement des données si le rôle change sur la même page.
  const target=this.auth.role()==='GERANT'?'/gestion-tournois':'/tournois';
  window.location.assign(target);
 }
}
