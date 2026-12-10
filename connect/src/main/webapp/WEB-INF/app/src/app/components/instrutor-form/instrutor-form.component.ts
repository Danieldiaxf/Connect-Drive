import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AbstractControl, FormBuilder, FormGroup, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { InstrutorService } from '../../services/instrutor.service';
import {
  BIO_MAX, CARRO_MAX, CITY_MAX, CNH_MAX, EMAIL_MAX, FOTO_MAX, NAME_MAX, PASSWORD_MAX, PASSWORD_MIN, PHONE_MAX, PLACA_MAX, UF_MAX,
  commonPersonValidators, digitsOnlyKeydown, getApiErrorMessage, markFormTouched, minimumAgeValidator, sanitizeDigits, sanitizePlate, trimControl
} from '../../shared/form-utils';

function precoHoraValidator(control: AbstractControl): ValidationErrors | null {
  const raw = String(control.value ?? '').trim();
  if (!raw) return null;
  if (!/^\d+(\.\d{1,2})?$/.test(raw)) return { priceFormat: true };
  const [intPart] = raw.split('.');
  if (intPart.length > 8) return { priceDigits: true };
  const n = Number(raw);
  if (!Number.isFinite(n) || n < 0) return { priceFormat: true };
  return null;
}

@Component({
  selector: 'app-instrutor-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <section class="page-header">
      <div>
        <span class="kicker">Cadastro</span>
        <h1>Novo Instrutor</h1>
        <p>Cadastre um instrutor com dados pessoais, CNH, veículo e valores.</p>
      </div>
      <a routerLink="/instrutores" class="btn-ghost">
        <svg width="18" height="18" viewBox="0 0 18 18" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M11.25 14.25L5.25 9L11.25 3.75" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
        Voltar para lista
      </a>
    </section>

    <section class="form-panel">
      <header class="form-panel-header">
        <div>
          <h2>Dados do Instrutor</h2>
          <p>Os campos seguem as mesmas regras de validação do backend.</p>
        </div>
        <div class="status-pill">Pessoais • CNH • Veículo</div>
      </header>

      <form [formGroup]="form" (ngSubmit)="salvar()" class="form-grid" novalidate>
        <div class="field-group">
          <label for="nome">Nome Completo</label>
          <input id="nome" formControlName="nome" [maxlength]="NAME_MAX" placeholder="Ex.: Carlos Henrique Souza" (blur)="trim('nome')">
          <small class="error" *ngIf="showError('nome')">{{ errorFor('nome', 'Nome') }}</small>
        </div>
        <div class="field-group">
          <label for="cpf">CPF</label>
          <input id="cpf" formControlName="cpf" inputmode="numeric" maxlength="11" placeholder="Somente números" (input)="onCpfInput($event)" (keydown)="onlyDigits($event)">
          <small class="error" *ngIf="showError('cpf')">{{ cpfError() }}</small>
        </div>
        <div class="field-group">
          <label for="dataNasc">Data de Nascimento</label>
          <input id="dataNasc" type="date" formControlName="dataNasc" [max]="maxBirthDateInstrutor">
          <small class="error" *ngIf="showError('dataNasc')">{{ dateError(21) }}</small>
        </div>
        <div class="field-group">
          <label for="sexo">Sexo</label>
          <select id="sexo" formControlName="sexo">
            <option value="">Selecione</option>
            <option value="MASCULINO">Masculino</option>
            <option value="FEMININO">Feminino</option>
            <option value="OUTRO">Outro</option>
          </select>
          <small class="error" *ngIf="showError('sexo')">{{ errorFor('sexo', 'Sexo') }}</small>
        </div>
        <div class="field-group">
          <label for="email">E-mail</label>
          <input id="email" type="email" formControlName="email" [maxlength]="EMAIL_MAX" placeholder="instrutor@connectdrive.com" (blur)="trim('email')">
          <small class="error" *ngIf="showError('email')">{{ emailError() }}</small>
        </div>
        <div class="field-group">
          <label for="senha">Senha</label>
          <input id="senha" type="password" formControlName="senha" [minlength]="PASSWORD_MIN" [maxlength]="PASSWORD_MAX" placeholder="Mín. 8 caracteres">
          <small class="hint">Use maiúscula, minúscula e número.</small>
          <small class="error" *ngIf="showError('senha')">{{ passwordError() }}</small>
        </div>
        <div class="field-group">
          <label for="telefone">Telefone</label>
          <input id="telefone" formControlName="telefone" [maxlength]="PHONE_MAX" placeholder="(00) 00000-0000" (blur)="trim('telefone')">
          <small class="error" *ngIf="showError('telefone')">{{ errorFor('telefone', 'Telefone') }}</small>
        </div>
        <div class="field-group">
          <label for="cidade">Cidade</label>
          <input id="cidade" formControlName="cidade" [maxlength]="CITY_MAX" placeholder="São Paulo" (blur)="trim('cidade')">
          <small class="error" *ngIf="showError('cidade')">{{ errorFor('cidade', 'Cidade') }}</small>
        </div>
        <div class="field-group">
          <label for="uf">UF</label>
          <input id="uf" formControlName="uf" maxlength="2" placeholder="SP" (input)="onUfInput($event)">
          <small class="error" *ngIf="showError('uf')">{{ ufError() }}</small>
        </div>
        <div class="field-group">
          <label for="numCnh">Número da CNH</label>
          <input id="numCnh" formControlName="numCnh" [maxlength]="CNH_MAX" placeholder="Digite o número da CNH" (blur)="trim('numCnh')">
          <small class="error" *ngIf="showError('numCnh')">{{ errorFor('numCnh', 'Número da CNH') }}</small>
        </div>
        <div class="field-group">
          <label for="categoriaCnh">Categoria CNH</label>
          <select id="categoriaCnh" formControlName="categoriaCnh">
            <option value="">Selecione</option>
            <option value="A">A</option>
            <option value="B">B</option>
            <option value="C">C</option>
            <option value="D">D</option>
            <option value="E">E</option>
          </select>
          <small class="error" *ngIf="showError('categoriaCnh')">{{ errorFor('categoriaCnh', 'Categoria da CNH') }}</small>
        </div>
        <div class="field-group">
          <label for="anosExperiencia">Anos de Experiência</label>
          <input id="anosExperiencia" type="number" min="0" step="1" formControlName="anosExperiencia" placeholder="Ex.: 5">
          <small class="error" *ngIf="showError('anosExperiencia')">{{ anosError() }}</small>
        </div>
        <div class="field-group">
          <label for="carro">Carro</label>
          <input id="carro" formControlName="carro" [maxlength]="CARRO_MAX" placeholder="Ex.: Fiat Argo" (blur)="trim('carro')">
          <small class="error" *ngIf="showError('carro')">{{ errorFor('carro', 'Carro') }}</small>
        </div>
        <div class="field-group">
          <label for="placaCarro">Placa do Carro</label>
          <input id="placaCarro" formControlName="placaCarro" [maxlength]="PLACA_MAX" placeholder="ABC1D23" (input)="onPlacaInput($event)">
          <small class="error" *ngIf="showError('placaCarro')">{{ errorFor('placaCarro', 'Placa do carro') }}</small>
        </div>
        <div class="field-group">
          <label for="precoHora">Preço por Hora (R$)</label>
          <input id="precoHora" type="number" min="0" step="0.01" formControlName="precoHora" placeholder="Ex.: 80.00">
          <small class="error" *ngIf="showError('precoHora')">{{ precoError() }}</small>
        </div>
        <div class="field-group field-full">
          <label for="bio">Biografia (opcional)</label>
          <textarea id="bio" formControlName="bio" rows="4" [maxlength]="BIO_MAX" placeholder="Fale um pouco sobre a experiência do instrutor" (blur)="trim('bio')"></textarea>
          <small class="error" *ngIf="showError('bio')">{{ errorFor('bio', 'Biografia') }}</small>
        </div>
        <div class="field-group field-full">
          <label for="fotoUrl">URL da Foto (opcional)</label>
          <input id="fotoUrl" formControlName="fotoUrl" [maxlength]="FOTO_MAX" placeholder="https://exemplo.com/foto.jpg" (blur)="trim('fotoUrl')">
          <small class="error" *ngIf="showError('fotoUrl')">{{ errorFor('fotoUrl', 'URL da foto') }}</small>
        </div>
        <div class="form-actions field-full">
          <button class="btn-ghost" type="button" routerLink="/instrutores">Cancelar</button>
          <button class="btn-primary" type="submit" [disabled]="salvando">
            <svg width="18" height="18" viewBox="0 0 18 18" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M15 5.25L6.75 13.5L3 9.75" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            {{ salvando ? 'Salvando...' : 'Salvar Instrutor' }}
          </button>
        </div>
      </form>
    </section>

    <div class="toast" *ngIf="mensagem" [class.toast-error]="erro">{{ mensagem }}</div>
  `,
  styles: [`
    .page-header { display:flex; flex-wrap:wrap; justify-content:space-between; align-items:flex-end; gap:1rem; }
    .kicker { color:#0052cc; font-weight:600; letter-spacing:.16em; text-transform:uppercase; font-size:.85rem; }
    h1 { font-size:clamp(2rem,5vw,3.4rem); margin:.4rem 0; letter-spacing:-.01em; }
    p { color:#4f4f4f; }
    .btn-ghost { display:flex; align-items:center; gap:.5rem; border:1px solid rgba(0,82,204,.4); color:#0052cc; padding:.7rem 1.4rem; border-radius:999px; text-decoration:none; font-weight:600; }
    .form-panel { background:#fff; border-radius:18px; border:1px solid #dfe3e8; box-shadow:0 40px 70px rgba(15,23,42,.08); overflow:hidden; }
    .form-panel-header { display:flex; flex-wrap:wrap; justify-content:space-between; gap:1rem; align-items:flex-start; padding:clamp(1.8rem,4vw,2.6rem); border-bottom:1px solid #eef1f6; }
    .form-panel-header h2 { font-size:1.6rem; margin-bottom:.4rem; }
    .status-pill { background:rgba(0,82,204,.12); color:#003d99; padding:.5rem 1.2rem; border-radius:999px; font-weight:600; }
    .form-grid { display:grid; grid-template-columns:repeat(auto-fit,minmax(280px,1fr)); gap:1.4rem; padding:clamp(1.8rem,4vw,2.6rem); }
    .field-group { display:flex; flex-direction:column; gap:.45rem; }
    .field-full { grid-column:1 / -1; }
    label { font-weight:600; }
    input, select, textarea { padding:.9rem 1.1rem; border-radius:12px; border:1px solid #dfe3e8; font-size:1rem; font-family:inherit; transition:border .2s ease, box-shadow .2s ease; }
    input:focus, select:focus, textarea:focus { outline:none; border-color:rgba(0,82,204,.8); box-shadow:0 0 0 4px rgba(0,82,204,.08); }
    textarea { resize:vertical; }
    .hint { color:#6b7280; font-size:.82rem; }
    .error { color:#dc2626; font-size:.82rem; min-height:1em; }
    .form-actions { display:flex; flex-wrap:wrap; justify-content:flex-end; gap:.8rem; margin-top:.6rem; }
    .btn-primary { display:flex; align-items:center; gap:.5rem; background:linear-gradient(135deg,#0052cc,#0066ff); color:#fff; border:none; padding:.9rem 2rem; border-radius:999px; font-weight:600; cursor:pointer; box-shadow:0 18px 40px rgba(0,82,204,.2); }
    .btn-primary:disabled { opacity:.6; cursor:not-allowed; box-shadow:none; }
    .toast { position:fixed; bottom:2rem; left:50%; transform:translateX(-50%); background:linear-gradient(135deg,rgba(34,197,94,.95),rgba(22,163,74,.95)); color:#fff; padding:.9rem 2.4rem; border-radius:999px; box-shadow:0 30px 60px rgba(22,163,74,.25); font-weight:600; z-index:20; max-width:min(90vw, 760px); text-align:center; }
    .toast-error { background:linear-gradient(135deg,rgba(239,68,68,.98),rgba(220,38,38,.98)); box-shadow:0 30px 60px rgba(220,38,38,.25); }
  `]
})
export class InstrutorFormComponent {
  form: FormGroup;
  salvando = false;
  mensagem = '';
  erro = false;
  readonly NAME_MAX = NAME_MAX;
  readonly EMAIL_MAX = EMAIL_MAX;
  readonly PASSWORD_MIN = PASSWORD_MIN;
  readonly PASSWORD_MAX = PASSWORD_MAX;
  readonly PHONE_MAX = PHONE_MAX;
  readonly CITY_MAX = CITY_MAX;
  readonly FOTO_MAX = FOTO_MAX;
  readonly CNH_MAX = CNH_MAX;
  readonly CARRO_MAX = CARRO_MAX;
  readonly PLACA_MAX = PLACA_MAX;
  readonly BIO_MAX = BIO_MAX;
  readonly maxBirthDateInstrutor = this.maxDateYearsAgo(21);

  constructor(private fb: FormBuilder, private instrutorService: InstrutorService, private router: Router) {
    this.form = this.fb.group({
      ...commonPersonValidators(),
      dataNasc: ['', [Validators.required, minimumAgeValidator(21)]],
      numCnh: ['', [Validators.required, Validators.maxLength(CNH_MAX)]],
      categoriaCnh: ['', [Validators.required]],
      carro: ['', [Validators.required, Validators.maxLength(CARRO_MAX)]],
      placaCarro: ['', [Validators.required, Validators.maxLength(PLACA_MAX)]],
      precoHora: ['', [Validators.required, precoHoraValidator]],
      bio: ['', [Validators.maxLength(BIO_MAX)]],
      anosExperiencia: ['', [Validators.required, Validators.min(0), Validators.pattern(/^\d+$/)]]
    });
  }

  onCpfInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.form.get('cpf')?.setValue(sanitizeDigits(input.value, 11), { emitEvent: false });
  }
  onUfInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.form.get('uf')?.setValue(input.value.toUpperCase().replace(/[^A-Z]/g, '').slice(0, 2), { emitEvent: false });
  }
  onPlacaInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.form.get('placaCarro')?.setValue(sanitizePlate(input.value), { emitEvent: false });
  }
  onlyDigits(event: KeyboardEvent): void { digitsOnlyKeydown(event); }
  trim(name: string): void { trimControl(this.form, name); }
  showError(name: string): boolean {
    const c = this.form.get(name);
    return !!c && c.invalid && (c.touched || c.dirty);
  }

  errorFor(name: string, label: string): string {
    const c = this.form.get(name);
    if (!c || !c.errors) return '';
    if (c.errors['required']) return `${label} é obrigatório.`;
    if (c.errors['maxlength']) return `${label} deve ter no máximo ${c.errors['maxlength'].requiredLength} caracteres.`;
    if (c.errors['minlength']) return `${label} deve ter no mínimo ${c.errors['minlength'].requiredLength} caracteres.`;
    if (c.errors['min']) return `${label} deve ser maior ou igual a ${c.errors['min'].min}.`;
    return `${label} inválido.`;
  }

  cpfError(): string {
    const c = this.form.get('cpf');
    if (!c?.errors) return '';
    if (c.errors['required']) return 'Por favor, informe o seu CPF.';
    if (c.errors['cpfLength']) return 'O CPF deve conter o total de 11 caracteres.';
    if (c.errors['cpfInvalid']) return 'Por favor, informe um CPF válido.';
    return 'CPF inválido.';
  }
  emailError(): string {
    const c = this.form.get('email');
    if (!c?.errors) return '';
    if (c.errors['required']) return 'Por favor, informe o seu e-mail.';
    if (c.errors['maxlength']) return `E-mail deve ter no máximo ${EMAIL_MAX} caracteres.`;
    if (c.errors['pattern']) return 'Deve ser um e-mail válido.';
    return 'E-mail inválido.';
  }
  passwordError(): string {
    const c = this.form.get('senha');
    if (!c?.errors) return '';
    if (c.errors['required']) return 'Por favor, informe a sua senha.';
    if (c.errors['minlength'] || c.errors['maxlength']) return `A senha deve ter entre ${PASSWORD_MIN} e ${PASSWORD_MAX} caracteres.`;
    if (c.errors['pattern']) return 'A senha deve conter pelo menos uma letra maiúscula, uma minúscula e um número.';
    return 'Senha inválida.';
  }
  ufError(): string {
    const c = this.form.get('uf');
    if (!c?.errors) return '';
    if (c.errors['required']) return 'Por favor, informe a sua UF.';
    if (c.errors['pattern'] || c.errors['maxlength']) return 'UF deve ter 2 letras.';
    return 'UF inválida.';
  }
  dateError(minYears: number): string {
    const c = this.form.get('dataNasc');
    if (!c?.errors) return '';
    if (c.errors['required']) return 'Por favor, informe a data de nascimento.';
    if (c.errors['pastDate'] || c.errors['dateInvalid']) return 'A data de nascimento deve ser inferior à data atual.';
    if (c.errors['minAge']) return `O instrutor deve ter pelo menos ${minYears} anos.`;
    return 'Data de nascimento inválida.';
  }
  precoError(): string {
    const c = this.form.get('precoHora');
    if (!c?.errors) return '';
    if (c.errors['required']) return 'Por favor, informe o preço por hora.';
    if (c.errors['priceDigits']) return 'O preço deve ter no máximo 8 dígitos inteiros.';
    if (c.errors['priceFormat']) return 'Informe um preço válido com até 2 casas decimais.';
    return 'Preço inválido.';
  }
  anosError(): string {
    const c = this.form.get('anosExperiencia');
    if (!c?.errors) return '';
    if (c.errors['required']) return 'Por favor, informe os anos de experiência.';
    if (c.errors['min'] || c.errors['pattern']) return 'Os anos de experiência devem ser um número inteiro maior ou igual a 0.';
    return 'Anos de experiência inválidos.';
  }

  salvar(): void {
    if (this.form.invalid) {
      markFormTouched(this.form);
      this.mensagem = 'Corrija os campos destacados antes de salvar.';
      this.erro = true;
      return;
    }
    this.salvando = true;
    this.mensagem = '';
    this.erro = false;
    const v = this.form.value;
    const payload = {
      nome: String(v.nome || '').trim(),
      cpf: sanitizeDigits(String(v.cpf || ''), 11),
      dataNasc: v.dataNasc,
      sexo: v.sexo,
      email: String(v.email || '').trim(),
      senha: v.senha,
      telefone: String(v.telefone || '').trim(),
      cidade: String(v.cidade || '').trim(),
      uf: String(v.uf || '').trim().toUpperCase(),
      fotoUrl: String(v.fotoUrl || '').trim() || undefined,
      numCnh: String(v.numCnh || '').trim(),
      categoriaCnh: v.categoriaCnh,
      carro: String(v.carro || '').trim(),
      placaCarro: sanitizePlate(String(v.placaCarro || '')),
      precoHora: Number(v.precoHora),
      bio: String(v.bio || '').trim(),
      anosExperiencia: Number(v.anosExperiencia)
    };
    this.instrutorService.salvar(payload).subscribe({
      next: () => {
        this.mensagem = 'Instrutor cadastrado com sucesso!';
        setTimeout(() => this.router.navigate(['/instrutores']), 1000);
      },
      error: (err) => {
        console.error(err);
        this.mensagem = getApiErrorMessage(err, 'Não foi possível cadastrar o instrutor. Verifique os dados.');
        this.erro = true;
        this.salvando = false;
        setTimeout(() => (this.mensagem = ''), 5000);
      },
      complete: () => {
        this.salvando = false;
      }
    });
  }

  private maxDateYearsAgo(years: number): string {
    const d = new Date();
    d.setFullYear(d.getFullYear() - years);
    return d.toISOString().slice(0, 10);
  }
}
