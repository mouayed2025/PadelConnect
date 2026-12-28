import {Component,Input,OnChanges} from '@angular/core';
@Component({
 selector:'app-photo',standalone:true,
 template:`<div class="photo" role="img" aria-label="Terrain de padel">
 @if(imageUrl&&!failed){<img [src]="imageUrl" alt="Photo du tournoi" (error)="failed=true">}
 </div>`
})
export class PhotoComponent implements OnChanges{
 @Input() imageUrl='';failed=false;
 ngOnChanges(){this.failed=false;}
}
