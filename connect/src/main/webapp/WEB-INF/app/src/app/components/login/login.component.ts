import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <section class="login-panel">
      <span class="kicker">Acesso</span>
      <h1>Entrar</h1>
      <p class="subtitle">Informe seu CPF e sua senha.</p>

      <form [formGroup]="form" (ngSubmit)="entrar()">
        <div class="field-group">
          <label for="cpf">CPF</label>
          <input id="cpf" formControlName="cpf" placeholder="Somente números" maxlength="11" autocomplete="username">
        </div>
        <div class="field-group">
          <label for="senha">Senha</label>
          <input id="senha" type="password" formControlName="senha" maxlength="72" autocomplete="current-password">
        </div>

        <p class="erro" *ngIf="mensagemErro">{{ mensagemErro }}</p>

        <button type="submit" class="btn-primary" [disabled]="form.invalid || carregando">
          {{ carregando ? 'Entrando...' : 'Entrar' }}
        </button>
      </form>

      <p class="links">
        Ainda não tem conta?
        <a routerLink="/alunos/novo">Cadastrar aluno</a> ou
        <a routerLink="/instrutores/novo">Cadastrar instrutor</a>
      </p>
    </section>
  `,
  styles: [`
    .login-panel { max-width:440px; width:100%; margin:0 auto; background:#fff; border-radius:16px; border:1px solid rgba(0,82,204,.18); box-shadow:0 30px 60px rgba(15,23,42,.12); padding:2.2rem; display:flex; flex-direction:column; gap:1rem; }
    .kicker { color:#0052cc; font-weight:600; letter-spacing:.18em; text-transform:uppercase; font-size:.8rem; }
    h1 { font-size:2rem; }
    .subtitle { color:#4f4f4f; }
    form { display:flex; flex-direction:column; gap:1rem; }
    .field-group { display:flex; flex-direction:column; gap:.35rem; }
    label { font-weight:600; font-size:.9rem; }
    input { padding:.75rem 1rem; border:1px solid #dfe3e8; border-radius:10px; }
    input:focus { outline:2px solid rgba(0,82,204,.35); border-color:#0052cc; }
    .erro { color:#b91c1c; background:#fee2e2; border-radius:10px; padding:.7rem 1rem; font-size:.92rem; }
    .btn-primary { background:linear-gradient(135deg,#0052cc,#0066ff); color:#fff; border:0; padding:.85rem 1.4rem; border-radius:999px; font-weight:600; cursor:pointer; }
    .btn-primary:disabled { opacity:.55; cursor:not-allowed; }
    .links { font-size:.92rem; color:#4f4f4f; }
    .links a { color:#0052cc; font-weight:600; text-decoration:none; }
  `]
})
export class LoginComponent {
  form: FormGroup;
  carregando = false;
  mensagemErro = '';

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {
    this.form = this.fb.group({
      cpf: ['', [Validators.required, Validators.maxLength(11)]],
      senha: ['', [Validators.required, Validators.maxLength(72)]]
    });
  }

  entrar(): void {
    if (this.form.invalid) {
      return;
    }
    this.carregando = true;
    this.mensagemErro = '';

    this.authService.login(this.form.value).subscribe({
      next: (usuario) => {
        this.carregando = false;
        this.router.navigate([usuario.tipo === 'ALUNO' ? '/alunos' : '/instrutores']);
      },
      error: (err: HttpErrorResponse) => {
        this.carregando = false;
        this.mensagemErro = err.status === 401
          ? 'CPF ou senha inválidos.'
          : 'Não foi possível entrar agora. Tente novamente.';
      }
    });
  }
}
