import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

export interface LoginRequest {
  cpf: string;
  senha: string;
}

export interface LoginResponse {
  id: number;
  nome: string;
  tipo: 'ALUNO' | 'INSTRUTOR';
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private baseUrl = '/auth';

  constructor(private http: HttpClient) {}

  login(dados: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.baseUrl}/login`, dados).pipe(
      // Guarda o usuario so para exibicao. O servidor nao mantem sessao.
      tap((usuario) => sessionStorage.setItem('usuario', JSON.stringify(usuario)))
    );
  }
}
