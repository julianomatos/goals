import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { Goal, GoalCreateRequest, GoalUpdateRequest } from '../models/goal.model';

@Injectable({
  providedIn: 'root',
})
export class GoalService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/goals`;

  getAll(): Observable<Goal[]> {
    return this.http.get<Goal[]>(this.baseUrl);
  }

  getById(id: number): Observable<Goal> {
    return this.http.get<Goal>(`${this.baseUrl}/${id}`);
  }

  create(payload: GoalCreateRequest): Observable<Goal> {
    return this.http.post<Goal>(this.baseUrl, payload);
  }

  update(id: number, payload: GoalUpdateRequest): Observable<Goal> {
    return this.http.put<Goal>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
