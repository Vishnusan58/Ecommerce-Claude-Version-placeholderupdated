import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Coupon } from '../models/coupon.model';

export interface CouponResponse {
  code: string;
  discountAmount: number;
  applied: boolean;
}

export interface ApplyCouponRequest {
  couponCode: string;
  orderAmount: number;
}

@Injectable({
  providedIn: 'root'
})
export class CouponService {
  private readonly API_URL = '/api/user/coupons';

  constructor(private http: HttpClient) {}

  getAvailableCoupons(): Observable<Coupon[]> {
    return this.http.get<Coupon[]>(`${this.API_URL}/available`);
  }

  applyCoupon(couponCode: string, orderAmount: number): Observable<CouponResponse> {
    const request: ApplyCouponRequest = { couponCode, orderAmount };
    return this.http.post<CouponResponse>(`${this.API_URL}/apply`, request);
  }
}
