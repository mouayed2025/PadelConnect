import {Routes} from '@angular/router';
import {CatalogComponent} from './catalog.component';
import {DetailComponent} from './detail.component';
import {RegisterComponent} from './register.component';
import {ManagerComponent} from './manager.component';
import {TournamentFormComponent} from './tournament-form.component';
import {managerGuard,playerGuard} from './auth.service';
export const routes:Routes=[
 {path:'',pathMatch:'full',redirectTo:'tournois'},
 {path:'tournois',component:CatalogComponent},
 {path:'mes-tournois',component:CatalogComponent,canActivate:[playerGuard],data:{mine:true}},
 {path:'tournois/:id/inscription',component:RegisterComponent,canActivate:[playerGuard]},
 {path:'tournois/:id',component:DetailComponent},
 {path:'gestion-tournois',component:ManagerComponent,canActivate:[managerGuard]},
 {path:'gestion-tournois/ajouter',component:TournamentFormComponent,canActivate:[managerGuard]},
 {path:'gestion-tournois/:id/modifier',component:TournamentFormComponent,canActivate:[managerGuard]},
 {path:'gestion-tournois/:id/suivi',component:DetailComponent,canActivate:[managerGuard],data:{manage:true}},
 {path:'**',redirectTo:'tournois'}
];
