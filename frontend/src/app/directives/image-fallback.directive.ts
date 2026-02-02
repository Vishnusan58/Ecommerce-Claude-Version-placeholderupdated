import { Directive, ElementRef, HostListener, Input } from '@angular/core';

@Directive({
  selector: 'img[appImageFallback]',
  standalone: true
})
export class ImageFallbackDirective {
  @Input() appImageFallback = '/assets/images/placeholder.svg';

  constructor(private el: ElementRef<HTMLImageElement>) {}

  @HostListener('error')
  onError(): void {
    const element = this.el.nativeElement;
    if (element.src !== this.appImageFallback) {
      element.src = this.appImageFallback;
    }
  }
}
