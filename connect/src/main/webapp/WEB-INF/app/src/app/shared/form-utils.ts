import { AbstractControl, FormGroup, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';

export const NAME_MAX = 120;
export const EMAIL_MAX = 160;
export const PASSWORD_MIN = 8;
export const PASSWORD_MAX = 72;
export const PHONE_MAX = 20;
export const CITY_MAX = 100;
export const UF_MAX = 2;
export const FOTO_MAX = 500;
export const CNH_MAX = 20;
export const CARRO_MAX = 100;
export const PLACA_MAX = 10;
export const BIO_MAX = 1000;

const EMAIL_REGEX = /^[\w-.]+@([\w-]+\.)+[\w-]{2,4}$/;
const PASSWORD_REGEX = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).*$/;

export function cpfValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const raw = String(control.value ?? '').trim();
    if (!raw) return null;
    if (!/^\d{11}$/.test(raw)) return { cpfLength: true };
    if (/^(\d)\1{10}$/.test(raw)) return { cpfInvalid: true };

    const digits = raw.split('').map((d) => Number(d));
    let d1 = 0;
    let d2 = 0;
    for (let i = 0; i < 9; i++) {
      d1 += digits[i] * (10 - i);
      d2 += digits[i] * (11 - i);
    }
    let r1 = (d1 * 10) % 11;
    if (r1 === 10) r1 = 0;
    if (r1 !== digits[9]) return { cpfInvalid: true };
    d2 += r1 * 2;
    let r2 = (d2 * 10) % 11;
    if (r2 === 10) r2 = 0;
    return r2 === digits[10] ? null : { cpfInvalid: true };
  };
}

export function minimumAgeValidator(minYears: number): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const value = control.value;
    if (!value) return null;
    const date = new Date(value + 'T00:00:00');
    if (Number.isNaN(date.getTime())) return { dateInvalid: true };
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    if (date >= today) return { pastDate: true };
    const limit = new Date(today);
    limit.setFullYear(limit.getFullYear() - minYears);
    return date <= limit ? null : { minAge: { minYears } };
  };
}

export function digitsOnlyKeydown(event: KeyboardEvent): void {
  const allowed = ['Backspace', 'Tab', 'ArrowLeft', 'ArrowRight', 'Delete', 'Home', 'End'];
  if (allowed.includes(event.key) || event.ctrlKey || event.metaKey) return;
  if (!/^\d$/.test(event.key)) event.preventDefault();
}

export function sanitizeDigits(value: string, max: number): string {
  return (value || '').replace(/\D/g, '').slice(0, max);
}

export function sanitizePlate(value: string): string {
  return (value || '').toUpperCase().replace(/[^A-Z0-9]/g, '').slice(0, PLACA_MAX);
}

export function trimControl(form: FormGroup, name: string): void {
  const control = form.get(name);
  if (!control || typeof control.value !== 'string') return;
  const trimmed = control.value.trim();
  if (trimmed !== control.value) control.setValue(trimmed, { emitEvent: false });
}

export function commonPersonValidators() {
  return {
    nome: ['', [Validators.required, Validators.maxLength(NAME_MAX)]],
    cpf: ['', [Validators.required, cpfValidator()]],
    dataNasc: ['', [Validators.required]],
    sexo: ['', [Validators.required]],
    email: ['', [Validators.required, Validators.maxLength(EMAIL_MAX), Validators.pattern(EMAIL_REGEX)]],
    senha: ['', [Validators.required, Validators.minLength(PASSWORD_MIN), Validators.maxLength(PASSWORD_MAX), Validators.pattern(PASSWORD_REGEX)]],
    telefone: ['', [Validators.required, Validators.maxLength(PHONE_MAX)]],
    cidade: ['', [Validators.required, Validators.maxLength(CITY_MAX)]],
    uf: ['', [Validators.required, Validators.maxLength(UF_MAX), Validators.pattern(/^[A-Za-z]{2}$/)]],
    fotoUrl: ['', [Validators.maxLength(FOTO_MAX)]]
  };
}

export function getApiErrorMessage(err: any, fallback: string): string {
  const body = err?.error;
  if (body && typeof body === 'object' && typeof body.mensagem === 'string' && body.mensagem.trim()) {
    return body.mensagem;
  }
  if (typeof body === 'string' && body.trim()) return body;
  return fallback;
}

export function markFormTouched(form: FormGroup): void {
  Object.values(form.controls).forEach((control) => control.markAsTouched());
}
