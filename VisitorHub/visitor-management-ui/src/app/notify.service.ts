import { Injectable } from '@angular/core';
import { ToastrService } from 'ngx-toastr';
@Injectable({
  providedIn: 'root'
})
export class NotifyService {

  constructor(private toastr: ToastrService) { }
  showSuccess(message: string, title: string = '') {
    this.toastr.success(message, title, {
      positionClass: 'toast-top-right',
      timeOut: 3000,// Toast display duration
      progressBar: true,

    });
  }

  // Error Toast
  showError(message: string, title: string = '') {
    this.toastr.error(message, title, {
      timeOut: 3000,
      positionClass: 'toast-top-right',
      progressBar: true
    });
  }

  // Info Toast
  showInfo(message: string, title: string = '') {
    this.toastr.info(message, title, {
      timeOut: 3000,
      positionClass: 'toast-top-right',
      progressBar: true
    });
  }

  // Warning Toast
  showWarning(message: string, title: string = '') {
    this.toastr.warning(message, title, {
      timeOut: 3000,
      positionClass: 'toast-top-right',
      progressBar: true
    });
  }

  // Custom Toast
  showCustom(message: string, title: string = '') {
    this.toastr.error(message, title, {
      timeOut: 3000,
      positionClass: 'toast-top-center',  // Correct class for top-center positioning
      progressBar: true
    });
  }

  /**
   * Clears **all toasts** currently displayed.
   */
  clearToasts() {
    this.toastr.clear();
  }

  /**
   * Removes a specific toast or **all toasts** if no ID is provided.
   * @param toastId Optional toast ID to remove a specific toast.
   */
  removeToast(toastId: number) {
    this.toastr.remove(toastId);
  }

}
