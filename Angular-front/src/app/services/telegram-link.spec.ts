import { TestBed } from '@angular/core/testing';

import { TelegramLink } from './telegram-link';

describe('TelegramLink', () => {
  let service: TelegramLink;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TelegramLink);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
