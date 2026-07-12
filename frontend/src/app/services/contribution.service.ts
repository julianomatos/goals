import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { Contribution, ContributionCreateRequest } from '../models/contribution.model';
import { Projection } from '../models/projection.model';

@Injectable({
  providedIn: 'root',
})
export class ContributionService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/goals`;

  getByGoalId(goalId: number): Observable<Contribution[]> {
    return this.http.get<Contribution[]>(`${this.baseUrl}/${goalId}/contributions`);
  }

  create(goalId: number, payload: ContributionCreateRequest): Observable<Contribution> {
    return this.http.post<Contribution>(`${this.baseUrl}/${goalId}/contributions`, payload);
  }

  getProjection(goalId: number): Observable<Projection> {
    return this.http.get<Projection>(`${this.baseUrl}/${goalId}/projection`);
  }
}
