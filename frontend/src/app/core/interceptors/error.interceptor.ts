import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';

import { ToastService } from '../../services/toast.service';

const HTTP_ERROR_MESSAGES: Record<number, string> = {
  0: 'Sem conexão com o servidor. Verifique sua internet.',
  400: 'Os dados enviados são inválidos. Verifique os campos.',
  404: 'O recurso solicitado não foi encontrado.',
  409: 'Conflito: o item já existe ou está em uso.',
  500: 'Erro interno no servidor. Tente novamente mais tarde.',
  503: 'Serviço indisponível no momento. Tente novamente em breve.',
};

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const toastService = inject(ToastService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      const message =
        HTTP_ERROR_MESSAGES[error.status] ??
        `Não foi possível completar a ação. (Erro ${error.status})`;

      toastService.error(message);

      return throwError(() => error);
    }),
  );
};
