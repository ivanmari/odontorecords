import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { DentalSupply } from './inventory';
import { handleHttpError } from './http-error';

@Injectable({
  providedIn: 'root'
})
export class InventoryService {
  private baseUrl = 'http://127.0.0.1:8080/inventory';

  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {
    return new HttpHeaders({
      'Authorization': 'Basic ' + btoa('ollie:gierke'),
      'Content-Type': 'application/json',
      'Accept': 'application/json'
    });
  }

  public getAllSupplies(): Observable<DentalSupply[]> {
    return this.http.get<DentalSupply[]>(this.baseUrl, { headers: this.getHeaders() })
      .pipe(catchError(this.handleError));
  }

  public addOrUpdateSupply(supply: DentalSupply): Observable<any> {
    return this.http.post(this.baseUrl, supply, { headers: this.getHeaders() })
      .pipe(catchError(this.handleError));
  }

  private handleError(error: any) {
    return handleHttpError('Inventory service request')(error);
  }
}
