import { Injectable } from '@angular/core';
import { HttpClient, HttpParams, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { catchError, map } from 'rxjs/operators';

import { Patient } from './patient';
import { PatientBasicInfo } from './patientbasic';
import { MouthData, ToothFace } from './mouthdata';
import { Practice } from './practice';
import { Charge } from './charge';
import { Installment } from './installment';
import { handleHttpError } from './http-error';

@Injectable({
  providedIn: 'root'
})
export class PatientService {
  private baseUrl = '';
  private patientsUrl = '/patients';
  private patientUrl = '/patient';

  constructor(private http: HttpClient) {}

  /** Builds a patient scoped url, e.g. patientUrl('42', 'tooth', 18) -> '/patient/42/tooth/18' */
  private patientPath(...segments: (string | number)[]): string {
    return [this.baseUrl + this.patientUrl, ...segments].join('/');
  }

  /** Unwraps the paged responses of the backend, which nest the payload under 'content'. */
  private content<T>(response$: Observable<any>): Observable<T> {
    return response$.pipe(
      map(response => (response && response.content !== undefined) ? response.content : response),
      catchError(handleHttpError())
    );
  }

  /** Reports whether a write request succeeded. */
  private ok(response$: Observable<HttpResponse<any>>): Observable<boolean> {
    return response$.pipe(
      map(res => res.ok),
      catchError(handleHttpError())
    );
  }

  public getAllPatients(): Observable<PatientBasicInfo[]> {
    console.log("Getting all patients");
    return this.content<PatientBasicInfo[]>(this.http.get<any>(this.baseUrl + this.patientsUrl));
  }

  public getPatients(lastName: string): Observable<PatientBasicInfo[]> {
    console.log("Getting patients with surname " + lastName);
    const params = new HttpParams().set('name', lastName);
    return this.content<PatientBasicInfo[]>(this.http.get<any>(this.baseUrl + this.patientUrl, { params }));
  }

  public getPatient(id: string): Observable<Patient> {
    console.log("Getting patient with id: " + id);
    return this.http.get<Patient>(this.patientPath(id))
      .pipe(catchError(handleHttpError()));
  }

  public getMouth(id: string): Observable<MouthData> {
    console.log("Getting patient mouth with id: " + id);
    return this.http.get<MouthData>(this.patientPath(id, 'graphmouth'))
      .pipe(catchError(handleHttpError()));
  }

  public addFacePractice(practice: Practice, patientId: string, tooth: number, face: string): Observable<any> {
    console.log(`Adding face practice to tooth: ${tooth} face: ${face} for patient: ${patientId}`);
    return this.ok(this.http.post(this.patientPath(patientId, tooth, face, 'practice'), practice, { observe: 'response' }));
  }

  public updateToothFacesStatus(patientId: string, toothId: number, faces: ToothFace[], date?: string, planned?: boolean): Observable<boolean> {
    console.log(`Updating multiple faces for tooth ${toothId} for patient ${patientId}`);
    const events = faces.map(f => ({
      toothId: toothId,
      face: f.faceName,
      filled: f.filled,
      planned: planned !== undefined ? planned : f.planned,
      date: date || new Date().toISOString()
    }));
    return this.ok(this.http.put(this.patientPath(patientId, 'tooth', toothId, 'faces'), events, { observe: 'response' }));
  }

  public deleteFacePractice(practiceId: string, patientId: string, tooth: number, face: string): Observable<boolean> {
    console.log(`Deleting face practice from tooth: ${tooth} face: ${face} for patient: ${patientId}`);
    return this.ok(this.http.delete(this.patientPath(patientId, tooth, face, 'practice') + practiceId, { observe: 'response' }));
  }

  public updateFacePractice(practice: Practice, patientId: string, tooth: number, face: string): Observable<boolean> {
    console.log(`Updating face practice for tooth: ${tooth} face: ${face} for patient: ${patientId}`);
    return this.ok(this.http.put(this.patientPath(patientId, tooth, face, 'practice'), practice, { observe: 'response' }));
  }

  public getFacePractices(patientId: string, tooth: number, face: string): Observable<Practice> {
    return this.http.get<Practice>(this.patientPath(patientId, tooth, face, 'practices'))
      .pipe(catchError(handleHttpError()));
  }

  public getToothPractices(patientId: string, tooth: number): Observable<{[face: string]: Practice[]}> {
    return this.http.get<{[face: string]: Practice[]}>(this.patientPath(patientId, tooth, 'practices'))
      .pipe(catchError(handleHttpError()));
  }

  public getPatientPractices(patientId: string): Observable<Practice[]> {
    return this.content<Practice[]>(this.http.get<any>(this.patientPath(patientId, 'practices')));
  }

  public updatePatient(patient: Patient): Observable<boolean> {
    console.log("Updating patient:", patient);
    return this.ok(this.http.put(this.baseUrl + this.patientUrl, patient, { observe: 'response' }));
  }

  public addPatient(patient: Patient): Observable<boolean> {
    console.log("Adding patient:", patient);
    return this.ok(this.http.post(this.baseUrl + this.patientUrl, patient, { observe: 'response' }));
  }

  public addGeneralPractice(patientId: string, practice: Practice, affectedPieces: string): Observable<boolean> {
    console.log(`Adding general practice for patient: ${patientId}`);
    const body = {
        patientId: patientId,
        code: practice.code,
        deliveryDate: practice.deliveryDate || new Date().toISOString(),
        price: practice.price || 0,
        comments: practice.comments || '',
        preexisting: false,
        done: practice.done,
        affectedPieces: affectedPieces
    };
    return this.ok(this.http.post(this.patientPath(patientId, 'practice'), body, { observe: 'response' }));
  }

  public delPatient(patientId: string): Observable<boolean> {
    console.log("Deleting patient:", patientId);
    return this.ok(this.http.delete(this.patientPath(patientId), { observe: 'response' }));
  }

  public updateToothStatus(patientId: string, toothId: number, status: string, planned: boolean, date?: string): Observable<boolean> {
    console.log(`Updating tooth ${toothId} status to ${status} for patient ${patientId}`);
    let params = new HttpParams().set('status', status).set('planned', planned.toString());
    if (date) params = params.set('date', date);
    return this.ok(this.http.put(this.patientPath(patientId, 'tooth', toothId, 'status'), null, { params, observe: 'response' }));
  }

  public updateToothFaceStatus(patientId: string, toothId: number, faceName: string, filled: boolean, planned: boolean, date?: string): Observable<boolean> {
    console.log(`Updating tooth ${toothId} face ${faceName} status for patient ${patientId}`);
    let params = new HttpParams().set('filled', filled.toString()).set('planned', planned.toString());
    if (date) params = params.set('date', date);
    return this.ok(this.http.put(this.patientPath(patientId, 'tooth', toothId, 'face', faceName), null, { params, observe: 'response' }));
  }

  public getCharges(patientId: string): Observable<Charge[]> {
    return this.content<Charge[]>(this.http.get<any>(this.patientPath(patientId, 'account', 'charges')));
  }

  public getInstallments(patientId: string): Observable<Installment[]> {
    return this.content<Installment[]>(this.http.get<any>(this.patientPath(patientId, 'account', 'installments')));
  }

  public addCharge(patientId: string, charge: Partial<Charge>): Observable<boolean> {
    return this.ok(this.http.post(this.patientPath(patientId, 'account', 'charges'), charge, { observe: 'response' }));
  }

  public addInstallment(patientId: string, installment: Partial<Installment>): Observable<boolean> {
    return this.ok(this.http.post(this.patientPath(patientId, 'account', 'installments'), installment, { observe: 'response' }));
  }

  public getBalance(patientId: string): Observable<number> {
    return this.http.get<any>(this.patientPath(patientId, 'balance'))
      .pipe(
        map(res => res.balance),
        catchError(handleHttpError())
      );
  }
}
